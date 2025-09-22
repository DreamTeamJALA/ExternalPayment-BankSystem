package org.jala.university.infrastructure.persistance;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.PaymentHistory;
import org.jala.university.domain.repository.PaymentHistoryRepository;
import java.util.List;
import java.util.UUID;

public final class PaymentHistoryRepositoryImpl
        extends CrudRepository<PaymentHistory, UUID>
        implements PaymentHistoryRepository {

    public PaymentHistoryRepositoryImpl(EntityManager entityManager) {
        super(PaymentHistory.class, entityManager);
    }

    @Override
    public List<PaymentHistory> findByUserId(UUID userId) {
        TypedQuery<PaymentHistory> query = getEntityManager()
                .createQuery(
                        "SELECT p FROM PaymentHistory p WHERE p.user.id = :uid ORDER BY p.paymentDate DESC",
                        PaymentHistory.class
                );
        query.setParameter("uid", userId);
        return query.getResultList();
    }

    @Override
    public List<PaymentHistory> findByAccountId(UUID accountId) {
        TypedQuery<PaymentHistory> query = getEntityManager()
                .createQuery(
                        "SELECT p FROM PaymentHistory p WHERE p.account.id = :aid ORDER BY p.paymentDate DESC",
                        PaymentHistory.class
                );
        query.setParameter("aid", accountId);
        return query.getResultList();
    }
}
