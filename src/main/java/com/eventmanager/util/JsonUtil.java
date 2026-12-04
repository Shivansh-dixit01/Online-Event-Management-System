package com.eventmanager.util;

import java.util.Map;

/**
 * Lightweight, dependency-free JSON serialization helpers for charts and activity polling.
 */
public final class JsonUtil {
    private JsonUtil() {
    }

    public static String escape(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(raw.length() + 8);
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    public static String toJsonStringArray(Iterable<String> items) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (String item : items) {
            if (!first) {
                sb.append(',');
            }
            sb.append('"').append(escape(item)).append('"');
            first = false;
        }
        sb.append(']');
        return sb.toString();
    }

    public static String toJsonIntArray(Iterable<Integer> items) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Integer item : items) {
            if (!first) {
                sb.append(',');
            }
            sb.append(item == null ? 0 : item);
            first = false;
        }
        sb.append(']');
        return sb.toString();
    }

    public static String mapKeysAsJsonArray(Map<String, Integer> map) {
        return toJsonStringArray(map.keySet());
    }

    public static String mapValuesAsJsonArray(Map<String, Integer> map) {
        return toJsonIntArray(map.values());
    }
}
