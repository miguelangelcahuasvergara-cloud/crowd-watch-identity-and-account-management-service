package com.crowdwatch.iaam.infrastructure.repositories;

import java.util.Optional;

import com.crowdwatch.iaam.domain.model.entities.Organization;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;


@ApplicationScoped
public class OrganizationRepository implements PanacheRepository<Organization> {
    public Optional<Organization> findByCode(String code) {
        return find("code", code).firstResultOptional();
    }

    public boolean existsByCode(String code) {
        return count("code", code) == 1;
    }
}
