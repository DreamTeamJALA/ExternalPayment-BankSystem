package org.jala.university.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.jala.university.commons.domain.BaseEntity;
import org.springframework.data.annotation.CreatedDate;

import java.util.Date;
import java.util.UUID;

@Entity
@Data
@Builder
@AllArgsConstructor
@Table(name = "users")
public final class User implements BaseEntity<UUID> {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column
    private String name;

    @Column
    private String surname;

    @Column
    private String email;

    @Column
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    private UserStatus status;

    @CreatedDate
    private Date created;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private UserAccount userAccount;

    public User() { }

    public void setUserAccount(UserAccount userAccount) {
        if (userAccount == null) {
            if (this.userAccount != null) {
                this.userAccount.setUser(null);
            }
        } else {
            userAccount.setUser(this);
        }
        this.userAccount = userAccount;
    }

    /**
     * Returns the unique identifier of this User.
     * Subclasses should not override unless necessary.
     *
     * @return UUID of the user
     */
    @Override
    public UUID getId() {
        return id;
    }
}
