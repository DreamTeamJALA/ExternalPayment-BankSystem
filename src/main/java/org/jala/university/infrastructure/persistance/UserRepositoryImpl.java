package org.jala.university.infrastructure.persistance;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.EntityTransaction;
import org.jala.university.commons.infrastructure.persistance.CrudRepository;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.repository.UserRepository;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of UserRepository using JPA, opening a fresh EntityManager per operation
 * to avoid concurrency or transaction conflicts.
 */
public final class UserRepositoryImpl extends CrudRepository<User, UUID> implements UserRepository {

    private static final EntityManagerFactory EMF =
            Persistence.createEntityManagerFactory("default");

    public UserRepositoryImpl() {
        super(User.class, null);
    }

    private EntityManager openEntityManager() {
        return EMF.createEntityManager();
    }

    /**
     * Finds a User by their email.
     *
     * @param email the email to search by
     * @return the User with the given email
     */
    @Override
    public User findByEmail(String email) {
        EntityManager em = openEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM User u WHERE u.email = :email", User.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    /**
     * Finds users whose name, surname, or email contains the given criteria string.
     *
     * @param criteria search string
     * @return list of matching users
     */
    @Override
    public List<User> findByNameSurnameEmail(String criteria) {
        EntityManager em = openEntityManager();
        try {
            String pattern = "%" + criteria + "%";
            return em.createQuery(
                            "SELECT u FROM User u WHERE u.email LIKE :c OR u.name LIKE :c OR u.surname LIKE :c",
                            User.class)
                    .setParameter("c", pattern)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    /**
     * Returns all users in the system.
     *
     * @return list of all Users
     */
    @Override
    public List<User> getAllUsers() {
        EntityManager em = openEntityManager();
        try {
            return em.createQuery("SELECT u FROM User u", User.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    @Override
    public long count() {
        EntityManager em = openEntityManager();
        try {
            return em.createQuery("SELECT COUNT(u) FROM User u", Long.class)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    @Override
    public User getById(UUID id) {
        EntityManager em = openEntityManager();
        try {
            return em.find(User.class, id);
        } finally {
            em.close();
        }
    }

    /**
     * Saves or updates the given User entity.
     * Begins and commits a transaction, or rolls back on failure.
     *
     * @param user the User entity to save
     * @return the persisted User entity
     */
    @Override
    public User persistUser(User user) {
        EntityManager em = openEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            User managed = (user.getId() == null)
                    ? user // persist new
                    : em.merge(user);
            if (user.getId() == null) {
                em.persist(managed);
            }
            tx.commit();
            return managed;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void removeById(UUID id) {
        EntityManager em = openEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            User user = em.find(User.class, id);
            if (user != null) {
                em.remove(user);
            }
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}
