package com.crowdwatch.iaam.domain.model.entities;

import static java.util.Objects.nonNull;

import org.apache.commons.lang3.RandomStringUtils;

import com.crowdwatch.iaam.domain.model.enums.Role;
import com.crowdwatch.iaam.infrastructure.config.converters.RoleConverter;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 12)
    private String code;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name = "email_address", nullable = false, unique = true)
    private String emailAddress;

    @Column(nullable = false)
    private String password;

    @Convert(converter = RoleConverter.class)
    @Column(nullable = false)
    private Role role;

    @Builder.Default()
    @Column(nullable = false)
    private boolean mustActivateRealTimeLocation = false;

    @ManyToOne()
    @JoinColumn(name = "organization_id", referencedColumnName = "id")
    private Organization organization;

    @PrePersist
    public void generateCode() {
        if(nonNull(code)) {
            return;
        }
        code = RandomStringUtils.randomAlphanumeric(12);
    }

    public void updateData(User user) {
        if(isValidString(user.firstName)) {
            firstName = user.firstName;
        }
        if(isValidString(user.lastName)) {
            lastName = user.lastName;
        }
        if(isValidString(user.username)) {
            username = user.username;
        }
        if(isValidString(user.password)) {
            password = BCrypt.withDefaults()
                .hashToString(12, user.password.toCharArray());
        }
    }

    boolean isValidString(String value) {
        return nonNull(value) && !value.isBlank() && !value.isEmpty();
    }
}
