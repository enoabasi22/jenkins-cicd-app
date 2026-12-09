package com.example;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CurrencyConverterTest {

    private final CurrencyConverter converter = new CurrencyConverter();

    @Test
    void convertsDollarsToNaira() {
        assertEquals(150000.0, converter.convert(100, "USD", "NGN"), 0.001);
    }

    @Test
    void convertsNairaToDollars() {
        assertEquals(10.0, converter.convert(15000, "NGN", "USD"), 0.001);
    }

    @Test
    void convertsBetweenTwoForeignCurrencies() {
        assertEquals(126.67, converter.convert(100, "GBP", "USD"), 0.001);
    }

    @Test
    void sameCurrencyReturnsSameAmount() {
        assertEquals(50.0, converter.convert(50, "NGN", "NGN"), 0.001);
    }

    @Test
    void currencyCodesAreNotCaseSensitive() {
        assertEquals(15000.0, converter.convert(10, "usd", "ngn"), 0.001);
    }

    @Test
    void negativeAmountIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> converter.convert(-5, "USD", "NGN"));
    }

    @Test
    void unsupportedCurrencyIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> converter.convert(10, "XYZ", "NGN"));
    }

    @Test
    void supportedCurrenciesAreRecognised() {
        assertTrue(converter.isSupported("GHS"));
        assertFalse(converter.isSupported("XYZ"));
    }
}