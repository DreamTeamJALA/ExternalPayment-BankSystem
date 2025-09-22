package org.jala.university;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.jala.university.application.facade.AccountFacade;
import org.jala.university.application.facade.AccountFacadeImpl;
import org.jala.university.application.facade.PaymentFacadeImpl;
import org.jala.university.application.mapper.*;
import org.jala.university.application.service.*;
import org.jala.university.domain.repository.*;
import org.jala.university.infrastructure.persistance.*;
import org.jala.university.application.facade.PaymentFacade;
/**
 * Factory class for creating and providing singleton services related to users, services,
 * providers, service types, and external payment account operations.
 */
public final class ServiceFactoryExternalPayment {

    private static final EntityManagerFactory ENTITY_MANAGER_FACTORY =
            Persistence.createEntityManagerFactory("default");
    private static EntityManager sharedEntityManager;
    private static ServiceService serviceService;
    private static ProviderService providerService;
    private static ServiceTypeService serviceTypeService;
    private static UserAccountRepository userAccountRepository;
    private static AccountFacade accountFacade;
    private static TransactionRepository transactionRepository;
    private static PaymentFacade paymentFacade;
    private static UserService userService;
    private static DebtService debtService;
    private static FavoriteServiceService favoriteServiceService;

    private ServiceFactoryExternalPayment() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Provides a shared EntityManager for lightweight use. Lazily initialized.
     *
     * @return a shared EntityManager instance
     */
    private static synchronized EntityManager getSharedEntityManager() {
        if (sharedEntityManager == null || !sharedEntityManager.isOpen()) {
            sharedEntityManager = ENTITY_MANAGER_FACTORY.createEntityManager();
        }
        return sharedEntityManager;
    }

    /**
     * Provides the singleton UserService instance.
     *
     * @return the UserService singleton
     */
    public static synchronized UserService userService() {
        if (userService == null) {
            UserRepository repo = new UserRepositoryImpl();
            userService = new UserServiceImpl(repo, new UserMapper());
        }
        return userService;
    }

    /**
     * Provides the singleton UserService instance.
     *
     * @return the UserService singleton
     */
    public static synchronized DebtService debtService() {
        if (debtService == null) {
            DebtRepository repo = new DebtRepositoryImpl();
            debtService = new DebtServiceImpl(repo, new DebtMapper());
        }
        return debtService;
    }

    /**
     * Provides the singleton ServiceService instance.
     *
     * @return the ServiceService singleton
     */
    public static synchronized ServiceService serviceService() {
        if (serviceService == null) {
            EntityManager em = getSharedEntityManager();
            ServiceRepository serviceRepo = new ServiceRepositoryImpl(em);
            ProviderRepository providerRepo = new ProviderRepositoryImpl(em);
            ServiceTypeRepository typeRepo = new ServiceTypeRepositoryImpl(em);
            serviceService = new ServiceServiceImpl(
                    serviceRepo,
                    new ServiceMapper(),
                    providerRepo,
                    typeRepo
            );
        }
        return serviceService;
    }

    /**
     * Provides the singleton ProviderService instance.
     *
     * @return the ProviderService singleton
     */
    public static synchronized ProviderService providerService() {
        if (providerService == null) {
            providerService = new ProviderServiceImpl(
                    new ProviderRepositoryImpl(getSharedEntityManager()),
                    new ProviderMapper(new ServiceTypeMapper()),
                    new ServiceRepositoryImpl(getSharedEntityManager())
            );
        }
        return providerService;
    }

    /**
     * Provides the singleton ServiceTypeService instance.
     *
     * @return the ServiceTypeService singleton
     */
    public static synchronized ServiceTypeService serviceTypeService() {
        if (serviceTypeService == null) {
            serviceTypeService = new ServiceTypeImpl(
                    new ServiceTypeRepositoryImpl(getSharedEntityManager()),
                    new ServiceTypeMapper()
            );
        }
        return serviceTypeService;
    }

    /**
     * Provides the singleton UserAccountRepository instance.
     *
     * @return the UserAccountRepository singleton
     */
    public static synchronized UserAccountRepository userAccountRepository() {
        if (userAccountRepository == null) {
            userAccountRepository = new UserAccountRepositoryImpl(
                    ENTITY_MANAGER_FACTORY.createEntityManager()
            );
        }
        return userAccountRepository;
    }

    /**
     * Provides the singleton AccountFacade instance.
     *
     * @return the AccountFacade singleton
     */
    public static synchronized AccountFacade accountFacade() {
        if (accountFacade == null) {
            accountFacade = new AccountFacadeImpl();
        }
        return accountFacade;
    }

    /**
     * Shortcut for obtaining a fresh EntityManager for account-specific operations.
     *
     * @return a new EntityManager instance for account operations
     */
    public static EntityManager getAccountEntityManager() {
        return ENTITY_MANAGER_FACTORY.createEntityManager();
    }

    /**
     * Delegates to another factory for creating AccountService.
     *
     * @return the AccountService instance from another factory
     */
    public static AccountService accountService() {
        return ServiceFactory.accountService();
    }

    public static synchronized PaymentFacade paymentFacade() {
        if (paymentFacade == null) {
            paymentFacade = new PaymentFacadeImpl();
        }
        return paymentFacade;
    }

    public static synchronized TransactionRepository transactionRepository() {
        if (transactionRepository == null) {
            transactionRepository = new TransactionRepositoryImpl();
        }
        return transactionRepository;
    }

    /**
     * Provides the singleton FavoriteServiceService instance.
     *
     * @return the FavoriteServiceService singleton
     */
    public static synchronized FavoriteServiceService favoriteServiceService() {
        if (favoriteServiceService == null) {
            favoriteServiceService = new FavoriteServiceServiceImpl();
        }
        return favoriteServiceService;
    }
}
