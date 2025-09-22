package org.jala.university.domain.repository;

import org.jala.university.commons.domain.Repository;
import org.jala.university.domain.entity.Debt;

import java.util.List;

public interface DebtRepository extends Repository<Debt, Integer> {
    List<Debt> findByContractNumber(String contractNumber);
    List<Debt> findByNit(String nit);
    List<Debt> findByCustomerCode(String customerCode);
}
