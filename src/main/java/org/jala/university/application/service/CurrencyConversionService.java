package org.jala.university.application.service;

/**
 * Service for converting monetary amounts between currencies.
 */
public interface CurrencyConversionService {
    /**
     * Converts an amount between currencies.
     *
     * @param amount the monetary amount to convert
     * @param fromCurrency the currency code of the source amount
     * @param toCurrency the currency code to convert to
     * @return the equivalent amount in the target currency
     * @throws IllegalArgumentException if currency codes are unsupported
     */
    double convert(double amount, String fromCurrency, String toCurrency);
}
