package org.jala.university.application.service;

import java.util.Map;

/**
 * Implementation of the currency conversion service.
 */
public class CurrencyConversionServiceImpl implements CurrencyConversionService {

    private static final Map<String, Double> USD_RATES = Map.of(
            "USD", 1.0,
            "MXP", 1 / 19.24,
            "COL", 1 / 4170.08,
            "BOB", 1 / 6.89,
            "EUR", 1 / 0.88
    );


    /**
     * @param amount       the monetary amount to convert
     * @param fromCurrency the currency code of the source amount
     * @param toCurrency   the currency code to convert to
     * @return
     */
    @Override
    public double convert(double amount, String fromCurrency, String toCurrency) {
        Double rateFrom = USD_RATES.get(fromCurrency);
        Double rateTo = USD_RATES.get(toCurrency);

        if (rateFrom == null || rateTo == null) {
            throw new IllegalArgumentException(
                    "Currency conversion not supported: " + fromCurrency + " → " + toCurrency
            );
        }
        double inUsd = amount * rateFrom;
        return inUsd / rateTo;
    }
}
