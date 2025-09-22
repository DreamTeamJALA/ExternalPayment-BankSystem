package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.AccountDto;
import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.mapper.ProviderMapper;
import org.jala.university.domain.entity.AccountStatus;
import org.jala.university.domain.entity.Currency;
import org.jala.university.domain.entity.Provider;
import org.jala.university.domain.entity.ProviderStatus;
import org.jala.university.domain.repository.ProviderRepository;
import org.jala.university.domain.repository.ServiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProviderServiceImpl implements ProviderService {

    private final ProviderRepository providerRepository;
    private final ProviderMapper providerMapper;
    private final ServiceRepository serviceRepository;

    private static final int UUID_BYTE_LENGTH = 16;
    private static final int BANK_CODE_LENGTH = 4;
    private static final int BRANCH_CODE_LENGTH = 4;
    private static final int ACCOUNT_TYPE_LENGTH = 2;
    private static final int SEQUENTIAL_LENGTH = 10;
    private static final int PREFIX_LENGTH = BANK_CODE_LENGTH + BRANCH_CODE_LENGTH + ACCOUNT_TYPE_LENGTH;

    public ProviderServiceImpl(ProviderRepository providerRepository,
                               ProviderMapper providerMapper,
                               ServiceRepository serviceRepository) {
        this.providerRepository = providerRepository;
        this.providerMapper = providerMapper;
        this.serviceRepository = serviceRepository;
    }

    /**
     * Saves a provider and creates an associated account if the provider is active.
     *
     * @param dto
     * @return
     */
    @Override
    public final ProviderDto saveProvider(ProviderDto dto) {
        Provider provider = providerMapper.mapFrom(dto);
        Provider saved = providerRepository.save(provider);
        if (saved.getId() == null) {
            Optional<Provider> opt = providerRepository.findByName(provider.getName());
            if (opt.isEmpty()) {
                throw new RuntimeException("Could not retrieve the newly created provider by name: "
                        + provider.getName());
            }
            saved = opt.get();
        }

        if (saved.getStatus() == ProviderStatus.ACTIVE) {
            String bankCode = "0101";
            String branchCode = "1234";
            String accountType = "02";
            String sequentialPart = generateSequentialPart();
            String accountNumber = bankCode + branchCode + accountType + sequentialPart;

            AccountDto accountDto = AccountDto.builder()
                    .accountNumber(accountNumber)
                    .name(saved.getName())
                    .balance(0.0)
                    .status(AccountStatus.ACTIVE)
                    .currency(Currency.USD)
                    .build();

            AccountDto created = ServiceFactoryExternalPayment.accountFacade().create(accountDto);
            UUID accountUuid = created.getId();

            if (accountUuid == null) {
                AccountDto fetched = ServiceFactoryExternalPayment.accountFacade().findByNumber(accountNumber);
                if (fetched == null || fetched.getId() == null) {
                    throw new RuntimeException("Could not retrieve the ID of the newly created account (accountNumber="
                            + accountNumber + ").");
                }
                accountUuid = fetched.getId();
            }

            byte[] accountBytes = uuidToBytes(accountUuid);
            EntityManager em = ServiceFactoryExternalPayment.getAccountEntityManager();
            em.getTransaction().begin();
            Provider providerToUpdate = em.find(Provider.class, saved.getId());
            providerToUpdate.setAccountId(accountBytes);
            em.merge(providerToUpdate);
            em.getTransaction().commit();
            em.close();
        }

        return providerMapper.mapTo(saved);
    }

    /**
     * @param dto
     */
    @Override
    public void updateProvider(ProviderDto dto) {
        Provider entity = providerRepository.findById(dto.getId());
        if (entity == null) {
            throw new RuntimeException("Provider not found: " + dto.getId());
        }

        entity.setName(dto.getName());
        entity.setInstitutionName(dto.getInstitutionName());
        entity.setStatus(dto.getStatus());
        entity.setRejectionReason(dto.getDocumentationNotes());

        providerRepository.save(entity);
    }

    /**
     * @return
     */
    @Override
    @Transactional(readOnly = true)
    public List<ProviderDto> getProviders() {
        return providerRepository.findAll()
                .stream()
                .map(providerMapper::mapTo)
                .collect(Collectors.toList());
    }

    /**
     * Genera la parte secuencial del número de cuenta.
     *
     * @return tring con 10 dígitos que representa la parte secuencial del número de cuenta
     */
    private String generateSequentialPart() {
        List<AccountDto> all = ServiceFactoryExternalPayment.accountFacade().findAll();
        long last = all.stream()
                .map(AccountDto::getAccountNumber)
                .filter(num -> num != null && num.length() == PREFIX_LENGTH + SEQUENTIAL_LENGTH)
                .map(num -> num.substring(PREFIX_LENGTH))
                .mapToLong(Long::parseLong)
                .max()
                .orElse(0L);
        return String.format("%010d", last + 1);
    }

    private byte[] uuidToBytes(UUID uuid) {
        ByteBuffer bb = ByteBuffer.wrap(new byte[UUID_BYTE_LENGTH]);
        bb.putLong(uuid.getMostSignificantBits());
        bb.putLong(uuid.getLeastSignificantBits());
        return bb.array();
    }

    private UUID bytesToUUID(byte[] bytes) {
        if (bytes.length != UUID_BYTE_LENGTH) {
            throw new IllegalArgumentException("The array must have length " + UUID_BYTE_LENGTH);
        }
        ByteBuffer bb = ByteBuffer.wrap(bytes);
        long high = bb.getLong();
        long low = bb.getLong();
        return new UUID(high, low);
    }

    @Override
    public final void deleteProvider(Integer id) {
        Provider provider = providerRepository.findById(id);
        if (provider == null) {
            throw new RuntimeException("Provider not found with ID: " + id);
        }

        if (serviceRepository.existsActiveServicesByProviderId(id)) {
            throw new RuntimeException("Cannot delete provider because it has active services. "
                    + "Please deactivate all services first.");
        }

        providerRepository.delete(provider);
    }

    public final List<ProviderDto> getAllProvidersOnlyCriteria(String criteria) {
        return providerRepository.findAllProvidersOnlyCriteria(criteria)
                .stream()
                .map(providerMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public final List<ProviderDto> getProvidersByStatus(ProviderStatus status) {
        return providerRepository.findAll()
                .stream()
                .filter(provider -> provider.getStatus() == status)
                .map(providerMapper::mapTo)
                .collect(Collectors.toList());
    }
}
