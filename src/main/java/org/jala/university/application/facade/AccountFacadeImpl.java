package org.jala.university.application.facade;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.mapper.AccountMapper;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.application.service.AccountService;
import org.jala.university.application.service.UserService;
import org.jala.university.domain.entity.Account;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.entity.UserAccount;
import org.jala.university.domain.repository.UserAccountRepository;

import java.util.List;
import java.util.UUID;

/**
 * Implementation of AccountFacade interface to handle account operations.
 */
public final class AccountFacadeImpl implements AccountFacade {
    private final AccountService accountService = ServiceFactoryExternalPayment.accountService();
    private final UserAccountRepository userAccountRepository = ServiceFactoryExternalPayment.userAccountRepository();
    private final AccountMapper accountMapper = new AccountMapper();
    private final UserMapper userMapper = new UserMapper();

    @Override
    public AccountDto create(AccountDto dto) {
        return accountService.createAccount(dto);
    }

    @Override
    public AccountDto findById(UUID id) {
        return accountService.getAllAccounts().stream()
                .filter(account -> account.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public AccountDto findByNumber(String number) {
        if (number == null) {
            return null;
        }
        return accountService.getAllAccounts().stream()
                .filter(account -> number.equals(account.getAccountNumber()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public AccountDto findByUser(UserDto userDto) {
        User user = userMapper.mapFrom(userDto);
        UserAccount userAccount = userAccountRepository.findByUser(user);
        if (userAccount == null) {
            return null;
        }
        return accountMapper.mapTo(userAccount.getAccount());
    }

    @Override
    public List<AccountDto> findAll() {
        return accountService.getAllAccounts();
    }

    @Override
    public void update(AccountDto dto) {
        accountService.updateAccount(dto);
    }

    @Override
    public void delete(UUID id) {
        AccountDto dto = findById(id);
        if (dto != null) {
            accountService.removeAccount(dto);
        }
    }

    @Override
    public void linkToUser(AccountDto accountDto, UserDto userDto) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("default");
        EntityManager em = emf.createEntityManager();

        UUID accountId = accountDto.getId();
        if (accountId == null) {
            AccountDto fetched = findByNumber(accountDto.getAccountNumber());
            if (fetched == null) {
                throw new RuntimeException("Account not found: " + accountDto.getAccountNumber());
            }
            accountId = fetched.getId();
        }

        Account accountRef = em.getReference(Account.class, accountId);
        UserService userService = ServiceFactoryExternalPayment.userService();
        UserDto persistedUserDto = userService.findById(userDto.getId());

        if (persistedUserDto == null) {
            throw new RuntimeException("User not found");
        }

        User userRef = userMapper.mapFrom(persistedUserDto);
        UserAccount userAccount = UserAccount.builder()
                .account(accountRef)
                .user(userRef)
                .build();

        userAccountRepository.save(userAccount);
        em.close();
        emf.close();
    }
}
