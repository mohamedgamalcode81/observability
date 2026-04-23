package com.ankabut.dxp.services.tracing;

import io.opentelemetry.api.trace.Span;
import io.opentelemetry.api.trace.SpanContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Locale;

/**
 * Lightweight utility for adding OpenTelemetry span attributes safely.
 */
public final class TracingUtil {

    private static final Logger log = LoggerFactory.getLogger(TracingUtil.class);

    private TracingUtil() {
        // Utility class
    }

    public static void setAttribute(String key, String value) {
        if (value != null) {
            setAttributeInternal(key, (span, normalizedKey) -> span.setAttribute(normalizedKey, value));
        }
    }

    public static void setAttribute(String key, boolean value) {
        setAttributeInternal(key, (span, normalizedKey) -> span.setAttribute(normalizedKey, value));
    }

    public static void setAttribute(String key, long value) {
        setAttributeInternal(key, (span, normalizedKey) -> span.setAttribute(normalizedKey, value));
    }

    public static void setAttribute(String key, int value) {
        setAttribute(key, (long) value);
    }

    public static void setAttribute(String key, double value) {
        setAttributeInternal(key, (span, normalizedKey) -> span.setAttribute(normalizedKey, value));
    }

    /**
     * Supports String, Boolean, Number values.
     */
    public static void setAttribute(String key, Object value) {
        if (value == null) {
            return;
        }
        if (value instanceof String str) {
            setAttribute(key, str);
            return;
        }
        if (value instanceof Boolean bool) {
            setAttribute(key, bool);
            return;
        }
        if (value instanceof Integer integer) {
            setAttribute(key, integer);
            return;
        }
        if (value instanceof Long l) {
            setAttribute(key, l);
            return;
        }
        if (value instanceof Double d) {
            setAttribute(key, d);
            return;
        }
        if (value instanceof Float f) {
            setAttribute(key, f.doubleValue());
            return;
        }
        if (value instanceof Number number) {
            setAttribute(key, number.doubleValue());
        }
    }

    public static void setAttributes(Map<String, ?> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            return;
        }
        attributes.forEach(TracingUtil::setAttribute);
    }

    public static void setCommonAttributes(String userId, String requestId) {
        setAttribute("user.id", userId);
        setAttribute("request.id", requestId);
    }

    private static void setAttributeInternal(String key, SpanSetter spanSetter) {
        String normalizedKey = normalizeKey(key);
        if (normalizedKey == null) {
            return;
        }

        Span span = Span.current();
        SpanContext spanContext = span.getSpanContext();
        if (!spanContext.isValid()) {
            // Optional debug signal when tracing context is absent.
            log.debug("Skipping span attribute because current span is invalid: key={}", normalizedKey);
            return;
        }

        spanSetter.set(span, normalizedKey);
    }

    private static String normalizeKey(String key) {
        if (key == null) {
            return null;
        }
        String trimmed = key.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        if (trimmed.length() == 1) {
            return trimmed.toLowerCase(Locale.ROOT);
        }
        return Character.toLowerCase(trimmed.charAt(0)) + trimmed.substring(1);
    }

    @FunctionalInterface
    private interface SpanSetter {
        void set(Span span, String normalizedKey);
    }
}
