<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Live System Activity" scope="request"/>
<%@ include file="/WEB-INF/jsp/fragments/header.jspf" %>

<div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center mb-4 gap-2">
    <div>
        <h1 class="h3 fw-bold mb-1">System Activity Audit Log</h1>
        <p class="text-muted small mb-0">
            Auto-refreshes every <span id="intervalLabel"><c:out value="${refreshSeconds}"/></span>s
            &bull; Last sync: <span id="lastUpdatedLabel">Just loaded</span>
        </p>
    </div>
    <div class="d-flex align-items-center gap-2">
        <span class="badge bg-success" id="liveBadge"><i class="bi bi-broadcast me-1"></i>Live Polling</span>
        <button type="button" id="togglePollingBtn" class="btn btn-outline-secondary btn-sm">Pause</button>
        <button type="button" id="refreshNowBtn" class="btn btn-primary btn-sm">Refresh Now</button>
    </div>
</div>

<div class="card border-0 shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover mb-0 small">
            <thead class="table-light">
            <tr>
                <th>Time</th>
                <th>Actor</th>
                <th>Action</th>
                <th>Entity</th>
                <th>Summary</th>
            </tr>
            </thead>
            <tbody id="activityTableBody">
            <c:forEach var="act" items="${activities}">
                <tr>
                    <td class="text-nowrap text-muted"><c:out value="${act.formattedCreatedAt}"/></td>
                    <td>
                        <div class="fw-semibold"><c:out value="${act.actorName}"/></div>
                        <div class="text-muted"><c:out value="${act.actorRole}"/></div>
                    </td>
                    <td><span class="badge bg-primary-subtle text-primary-emphasis"><c:out value="${act.activityType}"/></span></td>
                    <td><c:out value="${act.entityType}"/></td>
                    <td><c:out value="${act.summary}"/></td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<script>
(() => {
    const feedUrl = '${pageContext.request.contextPath}/admin/activity/feed';
    const intervalMs = Math.max(5, ${refreshSeconds}) * 1000;
    const tbody = document.getElementById('activityTableBody');
    const lastUpdated = document.getElementById('lastUpdatedLabel');
    const liveBadge = document.getElementById('liveBadge');
    const toggleBtn = document.getElementById('togglePollingBtn');
    const refreshBtn = document.getElementById('refreshNowBtn');
    let polling = true;
    let timer = null;

    function esc(str) {
        const div = document.createElement('div');
        div.textContent = str ?? '';
        return div.innerHTML;
    }

    async function fetchActivity() {
        try {
            const resp = await fetch(feedUrl, { headers: { 'Accept': 'application/json' } });
            if (!resp.ok) return;
            const data = await resp.json();
            if (!Array.isArray(data.items)) return;

            tbody.innerHTML = data.items.map(item => `
                <tr>
                    <td class="text-nowrap text-muted">\${esc(item.createdAt)}</td>
                    <td>
                        <div class="fw-semibold">\${esc(item.actorName)}</div>
                        <div class="text-muted">\${esc(item.actorRole)}</div>
                    </td>
                    <td><span class="badge bg-primary-subtle text-primary-emphasis">\${esc(item.activityType)}</span></td>
                    <td>\${esc(item.entityType)}</td>
                    <td>\${esc(item.summary)}</td>
                </tr>
            `).join('');
            lastUpdated.textContent = new Date().toLocaleTimeString();
        } catch (err) {
            // Keep existing table rows if transient fetch fails
        }
    }

    function startTimer() {
        stopTimer();
        timer = setInterval(fetchActivity, intervalMs);
    }

    function stopTimer() {
        if (timer) {
            clearInterval(timer);
            timer = null;
        }
    }

    toggleBtn.addEventListener('click', () => {
        polling = !polling;
        if (polling) {
            startTimer();
            toggleBtn.textContent = 'Pause';
            liveBadge.className = 'badge bg-success';
            liveBadge.innerHTML = '<i class="bi bi-broadcast me-1"></i>Live Polling';
            fetchActivity();
        } else {
            stopTimer();
            toggleBtn.textContent = 'Resume';
            liveBadge.className = 'badge bg-secondary';
            liveBadge.textContent = 'Paused';
        }
    });

    refreshBtn.addEventListener('click', fetchActivity);
    startTimer();
})();
</script>

<%@ include file="/WEB-INF/jsp/fragments/footer.jspf" %>
