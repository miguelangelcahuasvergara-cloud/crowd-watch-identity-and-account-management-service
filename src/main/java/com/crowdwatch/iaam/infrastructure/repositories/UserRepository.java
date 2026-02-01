package com.crowdwatch.iaam.infrastructure.repositories;

import java.util.List;
import java.util.Optional;

import com.crowdwatch.iaam.domain.model.entities.User;
import com.crowdwatch.iaam.domain.model.enums.Role;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UserRepository implements PanacheRepository<User> {
    public Optional<User> findByEmailAdrress(String emailAddress) {
        return find(
            "Select u from User u join fetch u.organization where u.emailAddress = ?1",
            emailAddress
        ).firstResultOptional();
    }
    public List<User> findUsersWithGivenRolesByOrganizationCode(
        String organizationCode,
        List<Role> roles
    ){
        return list("role IN (?1) AND organization.code = ?2", roles, organizationCode);
    }

    public boolean existsByCodeAndRole(String userCode, Role userRole) {
        return count("code = ?1 AND role = ?2", userCode, userRole) == 1;
    }
    public Optional<User> findByCode(String userCode) {
        return find(
            """
            Select u from User u where u.code = ?1
            """,
            userCode
        ).firstResultOptional();
    }
    public void deleteUser(User existingUser) {
        delete(existingUser);
    }
}
