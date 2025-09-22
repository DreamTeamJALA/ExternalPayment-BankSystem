package org.jala.university.application.mapper;

import org.jala.university.application.dto.DebtDto;
import org.jala.university.commons.application.mapper.Mapper;
import org.jala.university.domain.entity.Debt;
import org.springframework.stereotype.Component;

/**
 * Mapper class for converting between Debt entity and DebtDto.
 */
@Component
public final class DebtMapper implements Mapper<Debt, DebtDto> {

    @Override
    public DebtDto mapTo(final Debt debt) {
        if (debt == null) {
            return null;
        }

        return DebtDto.builder()
                .id(debt.getId())
                .contractNumber(debt.getContractNumber())
                .nit(debt.getNit())
                .customerCode(debt.getCustomerCode())
                .amount(debt.getAmount())
                .description(debt.getDescription())
                .dueDate(debt.getDueDate())
                .serviceType(debt.getServiceType())
                .status(debt.getStatus())
                .build();
    }

    @Override
    public Debt mapFrom(final DebtDto debtDto) {
        if (debtDto == null) {
            return null;
        }

        return Debt.builder()
                .id(debtDto.getId())
                .contractNumber(debtDto.getContractNumber())
                .nit(debtDto.getNit())
                .customerCode(debtDto.getCustomerCode())
                .amount(debtDto.getAmount())
                .description(debtDto.getDescription())
                .dueDate(debtDto.getDueDate())
                .serviceType(debtDto.getServiceType())
                .status(debtDto.getStatus())
                .build();
    }
}
