package org.jala.university.application.service;

import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.PaymentHistoryDto;
import org.jala.university.application.dto.PaymentRequestDto;
import org.jala.university.application.dto.PaymentResultDto;
import org.jala.university.application.facade.AccountFacade;
import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Default implementation of the payment service with payment history integration.
 */
public class PaymentServiceImpl implements PaymentService {

    private final CurrencyConversionService converter = new CurrencyConversionServiceImpl();
    private final TransactionService txService = new TransactionServiceImpl();
    private final AccountFacade accountFacade = ServiceFactoryExternalPayment.accountFacade();
    private final PaymentHistoryService historyService = new PaymentHistoryServiceImpl();

    /**
     * Executes payment logic between accounts. If successful, records a new PaymentHistory in DB.
     *
     * @param req Payment details (payerAccount, payeeAccount, service, selectedRates)
     * @return Payment result (success/failure with messages and balances)
     */
    @Override
    public PaymentResultDto executePayment(PaymentRequestDto req) {
        AccountDto payer = req.payerAccount();
        AccountDto payee = req.payeeAccount();

        List<PaymentRequestDto.RateItemDto> items = req.selectedRates();
        double totalServiceCost = items.stream().mapToDouble(PaymentRequestDto.RateItemDto::cost).sum();
        String serviceCurrency = items.get(0).currency();
        String payerCurrency = payer.getCurrency().name();

        double debitAmount = serviceCurrency.equals(payerCurrency)
                ? totalServiceCost
                : converter.convert(totalServiceCost, serviceCurrency, payerCurrency);

        if (payer.getBalance() < debitAmount) {
            return new PaymentResultDto(
                    false,
                    "Insufficient funds",
                    payer.getBalance(),
                    payee.getBalance()
            );
        }

        payer.setBalance(payer.getBalance() - debitAmount);
        payee.setBalance(payee.getBalance() + debitAmount);
        accountFacade.update(payer);
        accountFacade.update(payee);

        txService.record(payer.getId(), -debitAmount, "Payment for service " + req.service().getId());
        txService.record(payee.getId(), debitAmount, "Income from service " + req.service().getId());

        PaymentResultDto result = new PaymentResultDto(
                true,
                "Payment successful",
                payer.getBalance(),
                payee.getBalance()
        );

        if (result.success()) {
            String paymentReference = UUID.randomUUID().toString();
            String paymentDetailsJson = convertItemsToJson(items);
            UUID userId = req.payerUser().getId();

            PaymentHistoryDto historyDto = PaymentHistoryDto.builder()
                    .userId(userId)
                    .accountId(payer.getId())
                    .serviceId(req.service().getId())
                    .providerId(req.service().getProviderId())
                    .paymentReference(paymentReference)
                    .paymentDate(LocalDateTime.now())
                    .currency(serviceCurrency)
                    .amount(totalServiceCost)
                    .status("COMPLETED")
                    .paymentDetails(paymentDetailsJson)
                    .build();

            historyService.save(historyDto);
        }

        return result;
    }

    /**
     * Converts list of RateItemDto (name, cost, currency) to JSON String.
     *
     * @param items List of selected RateItemDto for payment
     * @return JSON array string of items, name, cost, currency.
     */
    private String convertItemsToJson(List<PaymentRequestDto.RateItemDto> items) {
        JSONArray jsonArray = new JSONArray();
        for (PaymentRequestDto.RateItemDto item : items) {
            JSONObject obj = new JSONObject();
            obj.put("name", item.name());
            obj.put("cost", item.cost());
            obj.put("currency", item.currency());
            jsonArray.put(obj);
        }
        return jsonArray.toString();
    }
}
