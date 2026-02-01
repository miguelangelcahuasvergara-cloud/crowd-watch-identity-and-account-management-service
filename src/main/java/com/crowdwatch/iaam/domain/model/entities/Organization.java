package com.crowdwatch.iaam.domain.model.entities;

import java.util.LinkedList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "organizations")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class Organization {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 12)
    private String code;

    @Column(name = "company_name", nullable = false, unique = true)
    private String companyName;

    @Column(nullable = false, unique = true, length = 11)
    private String ruc;

    @Column(name = "business_description", nullable = false)
    private String businessDescription;

    @Builder.Default
    @OneToMany(
        mappedBy = "organization"
    )
    private List<User> users = new LinkedList<>();
}
