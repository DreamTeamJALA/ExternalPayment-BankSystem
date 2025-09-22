package org.jala.university.application.facade;

import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.UserDto;

import java.util.List;
import java.util.UUID;

/**
 * Facade interface for managing accounts.
 */
public interface AccountFacade {

    /**
     * Creates a new account.
     * @param dto Account data transfer object
     * @return Created account DTO
     */
    AccountDto create(AccountDto dto);

    /**
     * Finds an account by its unique identifier.
     * @param id Account UUID
     * @return Account DTO if found, null otherwise
     */
    AccountDto findById(UUID id);

    /**
     * Finds an account by its number.
     * @param number Account number string
     * @return Account DTO if found, null otherwise
     */
    AccountDto findByNumber(String number);

    /**
     * Finds an account associated with a given user.
     * @param userDto User data transfer object
     * @return Account DTO if found, null otherwise
     */
    AccountDto findByUser(UserDto userDto);

    /**
     * Retrieves all accounts.
     * @return List of all Account DTOs
     */
    List<AccountDto> findAll();

    /**
     * Updates an existing account.
     * @param dto Account DTO with updated info
     */
    void update(AccountDto dto);

    /**
     * Deletes an account by its unique identifier.
     * @param id Account UUID
     */
    void delete(UUID id);

    /**
     * Links an account to a user.
     * @param accountDto Account DTO
     * @param userDto User DTO
     */
    void linkToUser(AccountDto accountDto, UserDto userDto);

}
