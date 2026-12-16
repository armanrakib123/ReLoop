package com.reloop.organization.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "organizations")
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private OrganizationCategory category;

    private String registrationNumber;
    private String countryCode = "BD";
    private String city;
    private Double latitude;
    private Double longitude;

    @Column(nullable = false, length = 30)
    private String verificationStatus = "PENDING";

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal trustScore = new BigDecimal("75.00");

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected Organization() {}

    public Organization(String code, String name, OrganizationCategory category, String registrationNumber,
                        String countryCode, String city, Double latitude, Double longitude) {
        this.code = code;
        this.name = name;
        this.category = category;
        this.registrationNumber = registrationNumber;
        this.countryCode = countryCode != null ? countryCode : "BD";
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public OrganizationCategory getCategory() { return category; }
    public String getRegistrationNumber() { return registrationNumber; }
    public String getCountryCode() { return countryCode; }
    public String getCity() { return city; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    public BigDecimal getTrustScore() { return trustScore; }
    public void setTrustScore(BigDecimal trustScore) { this.trustScore = trustScore; }
    public Instant getCreatedAt() { return createdAt; }
}
