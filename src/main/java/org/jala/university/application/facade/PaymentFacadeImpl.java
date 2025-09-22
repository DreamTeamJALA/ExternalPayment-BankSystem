package org.jala.university.application.facade;

import org.jala.university.application.dto.PaymentRequestDto;
import org.jala.university.application.dto.PaymentResultDto;
import org.jala.university.application.service.PaymentService;
import org.jala.university.application.service.PaymentServiceImpl;

public final class PaymentFacadeImpl implements PaymentFacade {
    private final PaymentService paymentService = new PaymentServiceImpl();

    @Override
    public PaymentResultDto pay(PaymentRequestDto request) {
        return paymentService.executePayment(request);
    }
}
