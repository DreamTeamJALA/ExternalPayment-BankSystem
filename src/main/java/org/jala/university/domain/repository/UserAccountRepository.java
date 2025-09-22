package org.jala.university.domain.repository;

import org.jala.university.commons.domain.Repository;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.entity.UserAccount;

import java.util.UUID;

/**
 * Repository interface for managing UserAccount persistence operations.
 */
public interface UserAccountRepository extends Repository<UserAccount, UUID> {

    /**
     * Finds the UserAccount associated with the given User.
     *
     * @param user the User entity to search by
     * @return the UserAccount linked to the User, or null if not found
     */
    UserAccount findByUser(User user);

    /**
     * Saves or updates the given UserAccount entity.
     *
     * @param userAccount the UserAccount to save
     * @return the persisted UserAccount
     */
    UserAccount save(UserAccount userAccount);
}
