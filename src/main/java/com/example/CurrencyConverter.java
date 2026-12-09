package com.example;

import java.util.Map;

public class CurrencyConverter {

    // Demo rates only: how many Naira one unit of each currency is worth.
    private static final Map<String, Double> RATES_TO_NGN = Map.of(
            "NGN", 1.0,
            "USD", 1500.0,
            "GBP", 1900.0,
            "EUR", 1650.0,
            "GHS", 100.0
    );

    public Map<String, Double> getRates() {
        return RATES_TO_NGN;
    }

    public boolean isSupported(String code) {
        return code != null && RATES_TO_NGN.containsKey(code.toUpperCase());
    }

    public double convert(double amount, String from, String to) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        if (!isSupported(from) || !isSupported(to)) {
            throw new IllegalArgumentException("Unsupported currency");
        }
        double inNaira = amount * RATES_TO_NGN.get(from.toUpperCase());
        double result = inNaira / RATES_TO_NGN.get(to.toUpperCase());
        return Math.round(result * 100.0) / 100.0;
    }
}