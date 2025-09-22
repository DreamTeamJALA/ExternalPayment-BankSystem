package org.jala.university.infrastructure.persistance;

import jakarta.persistence.EntityManager;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.ServiceEntity;
import org.jala.university.domain.entity.ServiceStatus;
import org.jala.university.domain.repository.ServiceRepository;

import java.util.List;

/**
 * Implementation of the ServiceRepository interface for database operations.
 */
public final class ServiceRepositoryImpl extends CrudRepository<ServiceEntity, Integer> implements ServiceRepository {

    /**
     * Constructs a new ServiceRepositoryImpl with the given EntityManager.
     * @param entityManager the EntityManager to be used for database operations
     */
    public ServiceRepositoryImpl(EntityManager entityManager) {
        super(ServiceEntity.class, entityManager);
    }

    @Override
    public List<ServiceEntity> findAllServices() {
        return getEntityManager()
                .createQuery("SELECT s FROM ServiceEntity s", ServiceEntity.class)
                .getResultList();
    }

    @Override
    public List<ServiceEntity> findAllServicesOnlyCriteria(String criteria) {
        String pattern = "%" + criteria + "%";
        return getEntityManager()
                .createQuery("SELECT s "
                        + "FROM ServiceEntity s INNER JOIN s.provider p "
                        + "WHERE p.name LIKE :criteria "
                        + "OR s.region LIKE :criteria "
                        + "OR s.country LIKE :criteria", ServiceEntity.class)
                .setParameter("criteria", pattern)
                .getResultList();
    }

    @Override
    public ServiceEntity saveService(ServiceEntity service) {
        getEntityManager().getTransaction().begin();
        try {
            if (service.getId() == null) {
                getEntityManager().persist(service);
            } else {
                service = getEntityManager().merge(service);
            }
            getEntityManager().getTransaction().commit();
            return service;
        } catch (Exception e) {
            getEntityManager().getTransaction().rollback();
            throw e;
        }
    }

    @Override
    public List<ServiceEntity> findByVerificationStatusTrue() {
        return getEntityManager()
                .createQuery("SELECT s FROM ServiceEntity s WHERE s.verificationStatus = true", ServiceEntity.class)
                .getResultList();
    }

    @Override
    public boolean existsActiveServicesByProviderId(Integer providerId) {
        Long count = getEntityManager()
                .createQuery("SELECT COUNT(s) FROM ServiceEntity s WHERE s.provider.id = :providerId "
                        + "AND s.status = :status", Long.class)
                .setParameter("providerId", providerId)
                .setParameter("status", ServiceStatus.APPROVED)
                .getSingleResult();
        return count > 0;
    }
}
