package org.jala.university.application.dto;

import java.util.List;

/**
 * DTO representing all necessary data to perform a payment.
 *
 * @param payerAccount  payer's account
 * @param payeeAccount  provider/receiver account
 * @param service       service information
 * @param selectedRates list of items (name, cost, currency)
 * @param payerUser     paying user information (UserDto)
 */
public record PaymentRequestDto(
        AccountDto payerAccount,
        AccountDto payeeAccount,
        ServiceDto service,
        List<RateItemDto> selectedRates,
        UserDto payerUser
) {
    public record RateItemDto(String name, double cost, String currency) {
    }
}
