package com.reloop.organization.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "branches")
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 50)
    private String branchType; // FACTORY, WAREHOUSE, RECYCLING_PLANT, LAB, DEPOT

    private String city;
    private String address;
    private Double latitude;
    private Double longitude;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Branch() {}

    public Branch(UUID organizationId, String name, String branchType, String city, String address, Double latitude, Double longitude) {
        this.organizationId = organizationId;
        this.name = name;
        this.branchType = branchType;
        this.city = city;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public UUID getId() { return id; }
    public UUID getOrganizationId() { return organizationId; }
    public String getName() { return name; }
    public String getBranchType() { return branchType; }
    public String getCity() { return city; }
    public String getAddress() { return address; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public Instant getCreatedAt() { return createdAt; }
}
