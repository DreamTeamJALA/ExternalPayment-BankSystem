package org.jala.university.application.service;

import org.jala.university.application.dto.DebtDto;
import org.jala.university.application.mapper.DebtMapper;
import org.jala.university.domain.entity.Debt;
import org.jala.university.domain.repository.DebtRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DebtServiceImpl implements DebtService {

    private final DebtRepository debtRepository;
    private final DebtMapper debtMapper;

    public DebtServiceImpl(DebtRepository debtRepository, DebtMapper debtMapper) {
        this.debtRepository = debtRepository;
        this.debtMapper = debtMapper;
    }

    @Override
    public final List<DebtDto> findByContractNumber(String contractNumber) {
        if (contractNumber.isEmpty()) {
            return List.of();
        }
        List<Debt> debts = debtRepository.findByContractNumber(contractNumber);
        if (debts.isEmpty()) {
            return List.of();
        }
        return debts
                .stream()
                .map(debtMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public final List<DebtDto> findByNit(String nit) {
        if (nit.isEmpty()) {
            return List.of();
        }
        List<Debt> debts = debtRepository.findByNit(nit);
        if (debts.isEmpty()) {
            return List.of();
        }
        return debts
                .stream()
                .map(debtMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public final List<DebtDto> findByCustomerCode(String customerCode) {
        if (customerCode.isEmpty()) {
            return List.of();
        }
        List<Debt> debts = debtRepository.findByCustomerCode(customerCode);
        if (debts.isEmpty()) {
            return List.of();
        }
        return debts
                .stream()
                .map(debtMapper::mapTo)
                .collect(Collectors.toList());
    }
}
