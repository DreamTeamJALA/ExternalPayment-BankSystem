package org.jala.university.infrastructure.persistance;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.entity.UserAccount;
import org.jala.university.domain.repository.UserAccountRepository;

import java.util.UUID;

/**
 * Repository implementation for managing UserAccount entities.
 */
public class UserAccountRepositoryImpl
        extends CrudRepository<UserAccount, UUID>
        implements UserAccountRepository {

    /**
     * Constructor that initializes the repository with the provided EntityManager.
     *
     * @param entityManager the EntityManager used for persistence operations
     */
    public UserAccountRepositoryImpl(EntityManager entityManager) {
        super(UserAccount.class, entityManager);
    }

    /**
     * Finds a UserAccount by its associated User.
     * Returns null if no UserAccount is found for the given User.
     *
     * @param user the User entity to search by
     * @return the UserAccount associated with the User or null if none found
     */
    @Override
    public UserAccount findByUser(User user) {
        try {
            return getEntityManager()
                    .createQuery(
                            "SELECT ua FROM UserAccount ua WHERE ua.user.id = :userId",
                            UserAccount.class
                    )
                    .setParameter("userId", user.getId())
                    .getSingleResult();
        } catch (NoResultException e) {
            return null;
        }
    }
}
