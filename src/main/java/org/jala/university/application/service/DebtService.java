package org.jala.university.application.service;

import org.jala.university.application.dto.DebtDto;

import java.util.List;

public interface DebtService {
    List<DebtDto> findByContractNumber(String contractNumber);
    List<DebtDto> findByNit(String nit);
    List<DebtDto> findByCustomerCode(String customerCode);
}
