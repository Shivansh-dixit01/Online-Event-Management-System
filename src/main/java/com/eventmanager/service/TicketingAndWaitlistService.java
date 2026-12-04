package com.eventmanager.service;

import com.eventmanager.config.TransactionManager;
import com.eventmanager.dao.ActivityDao;
import com.eventmanager.dao.EventDao;
import com.eventmanager.dao.NotificationDao;
import com.eventmanager.dao.PurchaseDao;
import com.eventmanager.dao.RegistrationDao;
import com.eventmanager.dao.TicketTypeDao;
import com.eventmanager.dao.WaitlistDao;
import com.eventmanager.exception.AuthorizationException;
import com.eventmanager.exception.BusinessRuleException;
import com.eventmanager.exception.ResourceNotFoundException;
import com.eventmanager.exception.ValidationException;
import com.eventmanager.model.ActivityType;
import com.eventmanager.model.AttendeeTicketView;
import com.eventmanager.model.Event;
import com.eventmanager.model.EventStatus;
import com.eventmanager.model.Notification;
import com.eventmanager.model.NotificationCategory;
import com.eventmanager.model.PaymentDemoRecord;
import com.eventmanager.model.PaymentStatus;
import com.eventmanager.model.Registration;
import com.eventmanager.model.RegistrationStatus;
import com.eventmanager.model.SystemActivity;
import com.eventmanager.model.TicketPurchase;
import com.eventmanager.model.TicketType;
import com.eventmanager.model.User;
import com.eventmanager.model.WaitlistEntry;
import com.eventmanager.model.WaitlistStatus;
import com.eventmanager.util.ValidationUtil;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Coordinates atomic ticket purchases, demo payments, cancellations, and transactional waitlist promotion.
 */
public class TicketingAndWaitlistService {
    private final TransactionManager transactionManager;
    private final EventDao eventDao;
    private final TicketTypeDao ticketTypeDao;
    private final RegistrationDao registrationDao;
    private final PurchaseDao purchaseDao;
    private final WaitlistDao waitlistDao;
    private final NotificationDao notificationDao;
    private final ActivityDao activityDao;
    private final SettingService settingService;

    public TicketingAndWaitlistService(
            TransactionManager transactionManager,
            EventDao eventDao,
            TicketTypeDao ticketTypeDao,
            RegistrationDao registrationDao,
            PurchaseDao purchaseDao,
            WaitlistDao waitlistDao,
            NotificationDao notificationDao,
            ActivityDao activityDao,
            SettingService settingService) {
        this.transactionManager = transactionManager;
        this.eventDao = eventDao;
        this.ticketTypeDao = ticketTypeDao;
        this.registrationDao = registrationDao;
        this.purchaseDao = purchaseDao;
        this.waitlistDao = waitlistDao;
        this.notificationDao = notificationDao;
        this.activityDao = activityDao;
        this.settingService = settingService;
    }

    public AttendeeTicketView purchaseTickets(
            User attendee,
            long eventId,
            long ticketTypeId,
            int quantity,
            String notes,
            String demoChannel) {
        if (quantity < 1) {
            throw new ValidationException("Quantity must be at least 1.");
        }
        int globalMax = settingService.getMaxTicketsPerOrder();
        if (quantity > globalMax) {
            throw new BusinessRuleException("Orders are currently limited to at most " + globalMax + " tickets.");
        }

        Event event = eventDao.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found."));
        if (event.getStatus() != EventStatus.APPROVED) {
            throw new BusinessRuleException("Tickets are only available for approved events.");
        }
        if (!event.isRegistrationOpen()) {
            throw new BusinessRuleException("Registration for this event is closed.");
        }

        String cleanNotes = ValidationUtil.optionalTrimmed(notes, 300, "Registration notes");
        String channel = ValidationUtil.optionalTrimmed(demoChannel, 40, "Demo channel");
        if (channel == null) {
            channel = "DEMO_CHECKOUT";
        }

        final String finalChannel = channel;
        long purchaseId = transactionManager.executeInTransaction(conn -> {
            TicketType ticketType = ticketTypeDao.findByIdForUpdate(conn, ticketTypeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Ticket tier not found."));
            if (!ticketType.getEventId().equals(eventId)) {
                throw new BusinessRuleException("Selected ticket tier does not belong to this event.");
            }
            if (!ticketType.isSalesOpen()) {
                throw new BusinessRuleException("Sales for this ticket tier have ended.");
            }
            if (quantity > ticketType.getMaxPerOrder()) {
                throw new BusinessRuleException("Maximum " + ticketType.getMaxPerOrder()
                        + " tickets allowed per order for " + ticketType.getName() + ".");
            }
            if (ticketType.getAvailableQuantity() < quantity) {
                throw new BusinessRuleException(
                        ticketType.getAvailableQuantity() == 0
                                ? "This ticket tier is sold out. You can join the event waitlist instead."
                                : "Only " + ticketType.getAvailableQuantity() + " ticket(s) remaining for "
                                + ticketType.getName() + ".");
            }

            // Deduct available inventory atomically
            ticketTypeDao.updateAvailableQuantity(conn, ticketTypeId, ticketType.getAvailableQuantity() - quantity);

            // Confirm registration
            Registration reg = new Registration();
            reg.setEventId(eventId);
            reg.setAttendeeId(attendee.getId());
            reg.setRegistrationCode(generateCode("REG"));
            reg.setNotes(cleanNotes);
            Registration savedReg = registrationDao.upsertConfirmed(conn, reg);

            // Create ticket purchase
            BigDecimal unitPrice = ticketType.getPrice();
            BigDecimal totalAmount = unitPrice.multiply(BigDecimal.valueOf(quantity));
            TicketPurchase purchase = new TicketPurchase();
            purchase.setRegistrationId(savedReg.getId());
            purchase.setEventId(eventId);
            purchase.setAttendeeId(attendee.getId());
            purchase.setTicketTypeId(ticketTypeId);
            purchase.setQuantity(quantity);
            purchase.setUnitPrice(unitPrice);
            purchase.setTotalAmount(totalAmount);
            purchase.setTicketCode(generateCode("TKT"));
            purchase.setStatus("ACTIVE");
            TicketPurchase savedPurchase = purchaseDao.createPurchase(conn, purchase);

            // Record clearly labeled demo payment without storing any card details
            PaymentDemoRecord demo = new PaymentDemoRecord();
            demo.setPurchaseId(savedPurchase.getId());
            demo.setDemoReference(generateCode("DEMO-PAY"));
            demo.setPaymentChannel(ticketType.isFree() ? "FREE_REGISTRATION" : finalChannel);
            demo.setPayerDisplayName(attendee.getFullName());
            demo.setAmount(totalAmount);
            demo.setStatus(PaymentStatus.DEMO_PAID);
            demo.setNote(ticketType.isFree()
                    ? "Free ticket confirmation (no payment required)"
                    : "Simulated demo checkout - no real card data collected or charged");
            purchaseDao.createDemoPayment(conn, demo);

            // Notify attendee
            Notification notification = new Notification();
            notification.setUserId(attendee.getId());
            notification.setEventId(eventId);
            notification.setCategory(NotificationCategory.PURCHASE);
            notification.setTitle("Ticket Confirmed: " + event.getTitle());
            notification.setMessage("Confirmed " + quantity + "x " + ticketType.getName()
                    + " (Ticket Code: " + savedPurchase.getTicketCode()
                    + ", Demo Ref: " + demo.getDemoReference() + ").");
            notificationDao.create(conn, notification);

            // Log system activity
            recordActivity(conn, attendee.getId(), attendee.getFullName(), attendee.getRole().name(),
                    ActivityType.TICKET_PURCHASED, "TICKET_PURCHASE", savedPurchase.getId(),
                    "Purchased " + quantity + "x " + ticketType.getName() + " for \"" + event.getTitle()
                            + "\" (" + demo.getDemoReference() + ").");

            return savedPurchase.getId();
        });

        return purchaseDao.findAttendeeTicketByPurchaseId(purchaseId, attendee.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Purchase confirmation could not be loaded."));
    }

    public WaitlistEntry joinWaitlist(User attendee, long eventId, long ticketTypeId, int requestedQuantity, String notes) {
        if (requestedQuantity < 1) {
            throw new ValidationException("Requested waitlist quantity must be at least 1.");
        }
        int globalMax = settingService.getMaxTicketsPerOrder();
        if (requestedQuantity > globalMax) {
            throw new BusinessRuleException("Waitlist requests cannot exceed " + globalMax + " ticket(s).");
        }

        Event event = eventDao.findById(eventId)
                .orElseThrow(() -> new ResourceNotFoundException("Event not found."));
        if (event.getStatus() != EventStatus.APPROVED || !event.isRegistrationOpen()) {
            throw new BusinessRuleException("Waitlist is only open for active approved events.");
        }
        String cleanNotes = ValidationUtil.optionalTrimmed(notes, 255, "Waitlist notes");

        WaitlistEntry created = transactionManager.executeInTransaction(conn -> {
            TicketType ticketType = ticketTypeDao.findByIdForUpdate(conn, ticketTypeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Ticket tier not found."));
            if (!ticketType.getEventId().equals(eventId)) {
                throw new BusinessRuleException("Ticket tier does not match event.");
            }
            if (ticketType.getAvailableQuantity() > 0) {
                throw new BusinessRuleException("Tickets are currently available (" + ticketType.getAvailableQuantity()
                        + " left). Please proceed to ticket purchase directly.");
            }
            if (requestedQuantity > ticketType.getMaxPerOrder()) {
                throw new BusinessRuleException("Waitlist request cannot exceed max per order ("
                        + ticketType.getMaxPerOrder() + ").");
            }
            if (waitlistDao.findActiveByTicketTypeAndAttendee(conn, ticketTypeId, attendee.getId()).isPresent()) {
                throw new BusinessRuleException("You are already on the waitlist for " + ticketType.getName() + ".");
            }

            WaitlistEntry entry = new WaitlistEntry();
            entry.setEventId(eventId);
            entry.setTicketTypeId(ticketTypeId);
            entry.setAttendeeId(attendee.getId());
            entry.setRequestedQuantity(requestedQuantity);
            entry.setStatus(WaitlistStatus.WAITING);
            entry.setNotes(cleanNotes);
            WaitlistEntry saved = waitlistDao.create(conn, entry);

            registrationDao.upsertWaitlisted(conn, eventId, attendee.getId(), generateCode("REG-WL"),
                    "Waitlisted for " + ticketType.getName());

            recordActivity(conn, attendee.getId(), attendee.getFullName(), attendee.getRole().name(),
                    ActivityType.WAITLIST_JOINED, "WAITLIST", saved.getId(),
                    "Joined waitlist for \"" + event.getTitle() + "\" (" + ticketType.getName()
                            + ", qty=" + requestedQuantity + ").");
            return saved;
        });

        int position = waitlistDao.calculateQueuePosition(ticketTypeId, created.getId());
        created.setQueuePosition(position);

        Notification n = new Notification();
        n.setUserId(attendee.getId());
        n.setEventId(eventId);
        n.setCategory(NotificationCategory.WAITLIST);
        n.setTitle("Waitlist Joined: " + event.getTitle());
        n.setMessage("You are currently #" + position + " in the queue for "
                + requestedQuantity + " ticket(s). You will be promoted automatically if spots open up.");
        notificationDao.create(n);

        return created;
    }

    public void leaveWaitlist(User attendee, long waitlistEntryId) {
        WaitlistEntry entry = waitlistDao.findById(waitlistEntryId)
                .orElseThrow(() -> new ResourceNotFoundException("Waitlist entry not found."));
        if (!entry.getAttendeeId().equals(attendee.getId())) {
            throw new AuthorizationException("You cannot cancel another attendee's waitlist entry.");
        }
        if (entry.getStatus() != WaitlistStatus.WAITING) {
            throw new BusinessRuleException("Only waiting entries can be cancelled.");
        }

        transactionManager.executeInTransaction(conn -> {
            waitlistDao.updateStatus(conn, waitlistEntryId, WaitlistStatus.CANCELLED, "Cancelled by attendee");
            Optional<Registration> reg = registrationDao.findByEventAndAttendee(conn, entry.getEventId(), attendee.getId());
            if (reg.isPresent() && reg.get().getStatus() == RegistrationStatus.WAITLISTED) {
                registrationDao.updateStatus(conn, reg.get().getId(), RegistrationStatus.CANCELLED);
            }
            recordActivity(conn, attendee.getId(), attendee.getFullName(), attendee.getRole().name(),
                    ActivityType.WAITLIST_LEFT, "WAITLIST", waitlistEntryId,
                    "Left waitlist for \"" + entry.getEventTitle() + "\".");
            return null;
        });
    }

    /**
     * Cancels an active ticket purchase, refunds the demo payment record, restores inventory,
     * and atomically promotes eligible waitlisted entries in FIFO order.
     *
     * @return number of waitlisted entries promoted
     */
    public int cancelPurchaseAndPromoteWaitlist(User attendee, long purchaseId) {
        boolean autoPromote = settingService.isAutoPromoteWaitlist();

        return transactionManager.executeInTransaction(conn -> {
            TicketPurchase purchase = purchaseDao.findPurchaseByIdForUpdate(conn, purchaseId)
                    .orElseThrow(() -> new ResourceNotFoundException("Ticket purchase not found."));
            if (!purchase.getAttendeeId().equals(attendee.getId())) {
                throw new AuthorizationException("You cannot cancel a ticket that does not belong to you.");
            }
            if (!purchase.isActive()) {
                throw new BusinessRuleException("This ticket purchase has already been cancelled.");
            }

            Event event = eventDao.findById(purchase.getEventId())
                    .orElseThrow(() -> new ResourceNotFoundException("Associated event not found."));
            TicketType ticketType = ticketTypeDao.findByIdForUpdate(conn, purchase.getTicketTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Ticket tier not found."));

            purchaseDao.markPurchaseCancelled(conn, purchaseId);
            purchaseDao.markDemoPaymentStatus(conn, purchaseId, PaymentStatus.DEMO_REFUNDED);

            int remainingActive = purchaseDao.countActivePurchasesForRegistration(conn, purchase.getRegistrationId());
            if (remainingActive == 0) {
                registrationDao.updateStatus(conn, purchase.getRegistrationId(), RegistrationStatus.CANCELLED);
            }

            int restoredAvailable = Math.min(ticketType.getTotalQuantity(),
                    ticketType.getAvailableQuantity() + purchase.getQuantity());
            ticketTypeDao.updateAvailableQuantity(conn, ticketType.getId(), restoredAvailable);

            Notification cancelNotice = new Notification();
            cancelNotice.setUserId(attendee.getId());
            cancelNotice.setEventId(event.getId());
            cancelNotice.setCategory(NotificationCategory.REGISTRATION);
            cancelNotice.setTitle("Ticket Cancelled: " + event.getTitle());
            cancelNotice.setMessage("Your ticket (" + purchase.getTicketCode()
                    + ") was cancelled and marked as Demo Refunded.");
            notificationDao.create(conn, cancelNotice);

            recordActivity(conn, attendee.getId(), attendee.getFullName(), attendee.getRole().name(),
                    ActivityType.REGISTRATION_CANCELLED, "TICKET_PURCHASE", purchaseId,
                    "Cancelled " + purchase.getQuantity() + "x " + ticketType.getName()
                            + " for \"" + event.getTitle() + "\".");

            int promotedCount = 0;
            if (autoPromote) {
                int currentAvailable = restoredAvailable;
                while (currentAvailable > 0) {
                    Optional<WaitlistEntry> candidateOpt =
                            waitlistDao.findNextEligibleForUpdate(conn, ticketType.getId(), currentAvailable);
                    if (candidateOpt.isEmpty()) {
                        break;
                    }
                    WaitlistEntry entry = candidateOpt.get();
                    int qtyNeeded = entry.getRequestedQuantity();
                    currentAvailable -= qtyNeeded;

                    ticketTypeDao.updateAvailableQuantity(conn, ticketType.getId(), currentAvailable);
                    waitlistDao.updateStatus(conn, entry.getId(), WaitlistStatus.PROMOTED,
                            "Auto-promoted into confirmed ticket reservation upon cancellation");

                    Registration promotedReg = new Registration();
                    promotedReg.setEventId(event.getId());
                    promotedReg.setAttendeeId(entry.getAttendeeId());
                    promotedReg.setRegistrationCode(generateCode("REG"));
                    promotedReg.setNotes("Promoted automatically from waitlist #" + entry.getId());
                    Registration savedReg = registrationDao.upsertConfirmed(conn, promotedReg);

                    BigDecimal unitPrice = ticketType.getPrice();
                    BigDecimal totalAmt = unitPrice.multiply(BigDecimal.valueOf(qtyNeeded));
                    TicketPurchase promoPurchase = new TicketPurchase();
                    promoPurchase.setRegistrationId(savedReg.getId());
                    promoPurchase.setEventId(event.getId());
                    promoPurchase.setAttendeeId(entry.getAttendeeId());
                    promoPurchase.setTicketTypeId(ticketType.getId());
                    promoPurchase.setQuantity(qtyNeeded);
                    promoPurchase.setUnitPrice(unitPrice);
                    promoPurchase.setTotalAmount(totalAmt);
                    promoPurchase.setTicketCode(generateCode("TKT-WL"));
                    promoPurchase.setStatus("ACTIVE");
                    TicketPurchase savedPromoPurchase = purchaseDao.createPurchase(conn, promoPurchase);

                    PaymentDemoRecord demo = new PaymentDemoRecord();
                    demo.setPurchaseId(savedPromoPurchase.getId());
                    demo.setDemoReference(generateCode("DEMO-WL"));
                    demo.setPaymentChannel("WAITLIST_AUTO_PROMOTION");
                    demo.setPayerDisplayName(entry.getAttendeeName());
                    demo.setAmount(totalAmt);
                    demo.setStatus(PaymentStatus.DEMO_PAID);
                    demo.setNote("Auto-promoted from waitlist (demo reservation - no card charged)");
                    purchaseDao.createDemoPayment(conn, demo);

                    Notification promoNotice = new Notification();
                    promoNotice.setUserId(entry.getAttendeeId());
                    promoNotice.setEventId(event.getId());
                    promoNotice.setCategory(NotificationCategory.WAITLIST);
                    promoNotice.setTitle("Waitlist Promoted! " + event.getTitle());
                    promoNotice.setMessage("Good news! A spot opened up and your waitlist request for "
                            + qtyNeeded + "x " + ticketType.getName()
                            + " has been promoted to Confirmed (Ticket: " + savedPromoPurchase.getTicketCode() + ").");
                    notificationDao.create(conn, promoNotice);

                    recordActivity(conn, entry.getAttendeeId(), entry.getAttendeeName(), "ATTENDEE",
                            ActivityType.WAITLIST_PROMOTED, "WAITLIST", entry.getId(),
                            "Promoted " + entry.getAttendeeName() + " from waitlist for \"" + event.getTitle()
                                    + "\" (" + qtyNeeded + "x " + ticketType.getName() + ").");

                    promotedCount++;
                }
            }

            return promotedCount;
        });
    }

    public List<AttendeeTicketView> getAttendeeTickets(long attendeeId) {
        return purchaseDao.findAttendeeTickets(attendeeId);
    }

    public List<Registration> getAttendeeRegistrations(long attendeeId) {
        return registrationDao.findByAttendeeId(attendeeId);
    }

    public List<WaitlistEntry> getAttendeeWaitlistEntries(long attendeeId) {
        return waitlistDao.findByAttendeeId(attendeeId);
    }

    private void recordActivity(
            Connection conn,
            Long actorId,
            String actorName,
            String actorRole,
            ActivityType type,
            String entityType,
            Long entityId,
            String summary) throws SQLException {
        SystemActivity activity = new SystemActivity();
        activity.setActorId(actorId);
        activity.setActorName(actorName);
        activity.setActorRole(actorRole);
        activity.setActivityType(type.name());
        activity.setEntityType(entityType);
        activity.setEntityId(entityId);
        activity.setSummary(summary);
        activityDao.record(conn, activity);
    }

    private String generateCode(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
