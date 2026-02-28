package com.cts.riskguard.payment.service;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

class MaskingTests {

    @Test
    void maskCard_neverReturnsRawCard() throws Exception {
        Method m = PremiumPaymentServiceImpl.class.getDeclaredMethod("maskCard", String.class);
        m.setAccessible(true);

        String raw = "1234567890123456";
        String masked = (String) m.invoke(null, raw);

        assertNotNull(masked);
        assertTrue(masked.endsWith("3456"));
        assertFalse(masked.contains("1234567890123456"));
        assertTrue(masked.startsWith("XXXX"));
    }
}

