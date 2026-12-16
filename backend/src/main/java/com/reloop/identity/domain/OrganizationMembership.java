package com.reloop.identity.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "organization_memberships",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "organization_id", "role_code"})
)
public class OrganizationMembership {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "role_code", nullable = false, length = 80)
    private String roleCode;

    private String department;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected OrganizationMembership() {}

    public OrganizationMembership(UUID userId, UUID organizationId, String roleCode, String department) {
        this.userId = userId;
        this.organizationId = organizationId;
        this.roleCode = roleCode;
        this.department = department;
    }

    public UUID getId() { return id; }
    public UUID getUserId() { return userId; }
    public UUID getOrganizationId() { return organizationId; }
    public String getRoleCode() { return roleCode; }
    public String getDepartment() { return department; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
}
