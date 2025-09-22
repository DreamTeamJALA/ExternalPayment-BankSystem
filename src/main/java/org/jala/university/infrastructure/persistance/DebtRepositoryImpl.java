package org.jala.university.infrastructure.persistance;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.jala.university.domain.entity.Debt;
import org.jala.university.domain.repository.DebtRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

import org.jala.university.commons.infrastructure.persistance.CrudRepository;

import jakarta.persistence.TypedQuery;

/**
 * Implementation of DebtRepository that handles debt-related database operations.
 * This class is final to prevent extension as it's not designed for inheritance.
 */
@Repository
public final class DebtRepositoryImpl extends CrudRepository<Debt, Integer> implements DebtRepository {

    private static final EntityManagerFactory EMF =
            Persistence.createEntityManagerFactory("default");

    public DebtRepositoryImpl() {
        super(Debt.class, EMF.createEntityManager());
    }

    private EntityManager openEntityManager() {
        return EMF.createEntityManager();
    }

    @Override
    public List<Debt> findByCustomerCode(String customerCode) {
        TypedQuery<Debt> query = getEntityManager().createQuery(
                "SELECT d FROM Debt d WHERE d.customerCode = :customerCode",
                Debt.class
        );
        query.setParameter("customerCode", customerCode);
        return query.getResultList();
    }

    @Override
    public List<Debt> findByNit(String nit) {
        TypedQuery<Debt> query = getEntityManager().createQuery(
                "SELECT d FROM Debt d WHERE d.nit = :nit",
                Debt.class
        );
        query.setParameter("nit", nit);
        return query.getResultList();
    }

    @Override
    public List<Debt> findByContractNumber(String contractNumber) {
        TypedQuery<Debt> query = getEntityManager().createQuery(
                "SELECT d FROM Debt d WHERE d.contractNumber = :contractNumber",
                Debt.class
        );
        query.setParameter("contractNumber", contractNumber);
        return query.getResultList();
    }
}
