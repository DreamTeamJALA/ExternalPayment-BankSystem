package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.jala.university.application.dto.PaymentHistoryDto;
import org.jala.university.application.mapper.PaymentHistoryMapper;
import org.jala.university.domain.entity.PaymentHistory;
import org.jala.university.domain.repository.PaymentHistoryRepository;
import org.jala.university.infrastructure.persistance.PaymentHistoryRepositoryImpl;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementation of PaymentHistoryService with transaction management.
 */
public final class PaymentHistoryServiceImpl implements PaymentHistoryService {
    private final EntityManagerFactory emf;
    private final EntityManager em;
    private final PaymentHistoryRepository repository;
    private final PaymentHistoryMapper mapper;

    public PaymentHistoryServiceImpl() {
        this.emf = Persistence.createEntityManagerFactory("default");
        this.em = emf.createEntityManager();
        this.repository = new PaymentHistoryRepositoryImpl(em);
        this.mapper = new PaymentHistoryMapper();
    }

    /**
     * Saves a payment history record to the database.
     * @param dto Payment history data transfer object
     * @return Saved PaymentHistoryDto
     */
    @Override
    public PaymentHistoryDto save(PaymentHistoryDto dto) {
        PaymentHistory entity = mapper.toEntity(dto);
        if (dto.getUserId() != null) {
            entity.setUser(em.getReference(org.jala.university.domain.entity.User.
                    class, dto.getUserId()));
        }
        if (dto.getAccountId() != null) {
            entity.setAccount(em.getReference(org.jala.university.domain.entity.Account.
                    class, dto.getAccountId()));
        }
        if (dto.getServiceId() != null) {
            entity.setService(em.getReference(org.jala.university.domain.entity.ServiceEntity.
                    class, dto.getServiceId()));
        }
        if (dto.getProviderId() != null) {
            entity.setProvider(em.getReference(org.jala.university.domain.entity.Provider.
                    class, dto.getProviderId()));
        }
        if (entity.getPaymentDate() == null) {
            entity.setPaymentDate(java.time.LocalDateTime.now());
        }
        PaymentHistory saved = repository.save(entity);
        return mapper.toDto(saved);
    }

    /**
     * Retrieves payment history by user ID.
     * @param userId User identifier
     * @return List of PaymentHistoryDto
     */
    @Override
    public List<PaymentHistoryDto> getByUserId(UUID userId) {
        return repository.findByUserId(userId).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    /**
     * Retrieves all payment history records.
     * @return List of PaymentHistoryDto
     */
    @Override
    public List<PaymentHistoryDto> getAll() {
        return repository.findAll().stream().map(mapper::toDto).collect(Collectors.toList());
    }

    /**
     * Retrieves payment history by account ID.
     * @param accountId Account identifier
     * @return List of PaymentHistoryDto
     */
    @Override
    public List<PaymentHistoryDto> getByAccountId(UUID accountId) {
        return repository.findByAccountId(accountId).stream().map(mapper::toDto).collect(Collectors.toList());
    }

    /**
     * Retrieves payment history by ID.
     * @param id Payment history identifier
     * @return PaymentHistoryDto or null if not found
     */
    @Override
    public PaymentHistoryDto getById(UUID id) {
        return repository.findById(id) == null ? null : mapper.toDto(repository.findById(id));
    }
}
