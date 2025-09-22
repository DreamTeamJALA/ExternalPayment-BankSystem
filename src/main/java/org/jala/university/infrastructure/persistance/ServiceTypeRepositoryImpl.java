package org.jala.university.infrastructure.persistance;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.ServiceType;
import org.jala.university.domain.repository.ServiceTypeRepository;

import java.util.List;
import java.util.Optional;

public class ServiceTypeRepositoryImpl extends CrudRepository<ServiceType, Integer> implements ServiceTypeRepository {

    public ServiceTypeRepositoryImpl(EntityManager entityManager) {
        super(ServiceType.class, entityManager);
    }

    @Override
    public final Optional<ServiceType> findByName(String name) {
        TypedQuery<ServiceType> query = getEntityManager().createQuery(
                "SELECT st FROM ServiceType st WHERE st.name = :name",
                ServiceType.class
        );
        query.setParameter("name", name);
        List<ServiceType> results = query.getResultList();
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public final List<ServiceType> getServices() {
        TypedQuery<ServiceType> query = getEntityManager().createQuery(
                "SELECT st FROM ServiceType st",
                ServiceType.class
        );
        return query.getResultList();
    }
}
