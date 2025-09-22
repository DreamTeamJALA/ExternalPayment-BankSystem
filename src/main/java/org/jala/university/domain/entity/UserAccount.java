package org.jala.university.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.jala.university.commons.domain.BaseEntity;

import java.util.UUID;

/**
 * Entity representing the association between a User and an Account.
 */
@Entity
@Table(name = "user_accounts")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAccount implements BaseEntity<UUID> {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(cascade = { CascadeType.PERSIST, CascadeType.MERGE })
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @OneToOne(cascade = CascadeType.MERGE)
    @JoinColumn(name = "account_id", nullable = false, unique = true)
    private Account account;

    /**
     * Sets the user for this UserAccount and maintains bidirectional relationship consistency.
     * Subclasses overriding this method must ensure the consistency of the user-userAccount relation.
     *
     * @param user the User to associate
     */
    public void setUser(User user) {
        this.user = user;
        if (user != null) {
            user.setUserAccount(this);
        }
    }

    /**
     * Returns the unique identifier of this UserAccount.
     * Subclasses should not override unless necessary.
     *
     * @return UUID of the UserAccount
     */
    @Override
    public UUID getId() {
        return id;
    }
}
