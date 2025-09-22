package org.jala.university.application.service;

import org.jala.university.application.dto.PaymentRequestDto;
import org.jala.university.application.dto.PaymentResultDto;

public interface PaymentService {
    PaymentResultDto executePayment(PaymentRequestDto request);
}
