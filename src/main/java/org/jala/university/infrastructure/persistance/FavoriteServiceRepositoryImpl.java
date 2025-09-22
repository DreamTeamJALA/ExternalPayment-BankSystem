package org.jala.university.infrastructure.persistance;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.FavoriteService;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.repository.FavoriteServiceRepository;

import java.util.List;
import java.util.UUID;

public class FavoriteServiceRepositoryImpl extends CrudRepository<FavoriteService, Integer>
        implements FavoriteServiceRepository {

    public FavoriteServiceRepositoryImpl(EntityManager entityManager) {
        super(FavoriteService.class, entityManager);
    }

    @Override
    public final List<FavoriteService> findByUser(User user) {
        return getEntityManager()
                .createQuery("SELECT f FROM FavoriteService f WHERE f.user = :user", FavoriteService.class)
                .setParameter("user", user)
                .getResultList();
    }

    @Override
    public final boolean isFavorite(UUID userId, Integer serviceId) {
        try {
            getEntityManager()
                    .createQuery(
                            "SELECT f FROM FavoriteService f WHERE f.user.id = :userId AND f.service.id = :serviceId",
                            FavoriteService.class)
                    .setParameter("userId", userId)
                    .setParameter("serviceId", serviceId)
                    .getSingleResult();
            return true;
        } catch (NoResultException e) {
            return false;
        }
    }

    @Override
    public final void removeFavorite(UUID userId, Integer serviceId) {
        getEntityManager()
                .createQuery(
                        "DELETE FROM FavoriteService f WHERE f.user.id = :userId AND f.service.id = :serviceId")
                .setParameter("userId", userId)
                .setParameter("serviceId", serviceId)
                .executeUpdate();
    }
}
