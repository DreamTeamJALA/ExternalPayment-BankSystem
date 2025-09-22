package org.jala.university.application.facade;

import org.jala.university.application.dto.PaymentRequestDto;
import org.jala.university.application.dto.PaymentResultDto;

public interface PaymentFacade {
    PaymentResultDto pay(PaymentRequestDto request);
}
