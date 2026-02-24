package com.enterprise.lims.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Role entity for role-based access control
 */
@Entity
@Table(name = "roles", indexes = {
    @Index(name = "idx_role_name", columnList = "name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Role extends BaseEntity {

    @Column(name = "name", unique = true, nullable = false, length = 50)
    private String name;

    @Column(name = "description", length = 255)
    private String description;

    @ManyToMany(mappedBy = "roles")
    @Builder.Default
    private Set<User> users = new HashSet<>();

    /**
     * Predefined system roles
     */
    public static class RoleName {
        public static final String ADMIN = "ROLE_ADMIN";
        public static final String DOCTOR = "ROLE_DOCTOR";
        public static final String LAB_TECHNICIAN = "ROLE_LAB_TECHNICIAN";
        public static final String RECEPTIONIST = "ROLE_RECEPTIONIST";
    }
}
