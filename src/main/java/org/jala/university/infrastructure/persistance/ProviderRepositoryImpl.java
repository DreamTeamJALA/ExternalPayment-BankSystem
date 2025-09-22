package org.jala.university.infrastructure.persistance;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.Provider;
import org.jala.university.domain.entity.ProviderStatus;
import org.jala.university.domain.repository.ProviderRepository;

import java.util.List;
import java.util.Optional;

public final class ProviderRepositoryImpl extends CrudRepository<Provider, Integer> implements ProviderRepository {

    public ProviderRepositoryImpl(EntityManager entityManager) {
        super(Provider.class, entityManager);
    }

    @Override
    public List<Provider> findByStatus(ProviderStatus status) {
        TypedQuery<Provider> query = getEntityManager().createQuery(
                "SELECT p FROM Provider p WHERE p.status = :status",
                Provider.class
        );
        query.setParameter("status", status);
        return query.getResultList();
    }

    @Override
    public Optional<Provider> findByName(String name) {
        TypedQuery<Provider> query = getEntityManager().createQuery(
                "SELECT p FROM Provider p WHERE p.name = :name",
                Provider.class
        );
        query.setParameter("name", name);
        List<Provider> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public List<Provider> findAllProvidersOnlyCriteria(String criteria) {
        if (criteria == null || criteria.trim().isEmpty()) {
            return findAll();
        }

        String pattern = "%" + criteria.toLowerCase().trim() + "%";
        return getEntityManager()
                .createQuery("SELECT p "
                        + "FROM Provider p "
                        + "WHERE LOWER(p.name) LIKE :criteria "
                        + "OR LOWER(p.institutionName) LIKE :criteria", Provider.class)
                .setParameter("criteria", pattern)
                .getResultList();
    }
}
