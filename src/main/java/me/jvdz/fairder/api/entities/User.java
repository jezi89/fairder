package me.jvdz.fairder.api.entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Local user entity linked to a Keycloak identity.
 *
 * <p>Keycloak handles authentication and authorization. This entity stores
 * additional application data such as the user's role, verification status
 * and contract details.</p>
 */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * The Keycloak subject uniquely links the local user to the corresponding
     * identity in Keycloak. PW en login data are provided by Keycloak.
     */
    @NotBlank
    @Column(nullable = false)
    private String keycloakSubject;

    @Column(unique = true)
    private String email;

    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserPrimaryRole primaryRole;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status;

    /*
     * Only relevant for freelancers. This field remains empty for employers
     * and administrators in V1.
     */

    @Enumerated(EnumType.STRING)
    private EmploymentType employmentType;

    /*
     * The Chamber of Commerce number and VAT ID are stored as text.
     * Validation is performed against external sources such as the Dutch
     * Business Register and VIES.
     */
    private String kvkNumber;

    /**
     * V1 contract form harness: with UITZENDPAYROLL we record the agency party as intake data. Matching, bookings,
     * timesheets and disputes deliberately remain blind to these fields.
     */
    private String intermediaryName;
    private String intermediaryKvKNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus verificationStatus = VerificationStatus.UNVERIFIED;


    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /**
     * JPA requires a protected no-argument constructor to reconstruct entities
     * from database records.
     */
    protected User() {
    }

    public User(String keycloakSubject, String email, String displayName, UserPrimaryRole primaryRole) {
        this.keycloakSubject = keycloakSubject;
        this.email = email;
        this.displayName = displayName;
        this.primaryRole = primaryRole;
        this.status = UserStatus.ACTIVE;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getKeycloakSubject() {
        return keycloakSubject;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    public UserPrimaryRole getPrimaryRole() {
        return primaryRole;
    }

    public void setPrimaryRole(UserPrimaryRole primaryRole) {
        this.primaryRole = primaryRole;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public EmploymentType getEmploymentType() {
        return employmentType;
    }

    public void setEmploymentType(EmploymentType employmentType) {
        this.employmentType = employmentType;
    }


    public String getIntermediaryKvKNumber() {
        return intermediaryKvKNumber;
    }

    public void setIntermediaryKvKNumber(String intermediaryKvKNumber) {
        this.intermediaryKvKNumber = intermediaryKvKNumber;
    }

    public String getIntermediaryName() {
        return intermediaryName;
    }

    public void setIntermediaryName(String intermediaryName) {
        this.intermediaryName = intermediaryName;
    }

    public String getKvkNumber() {
        return kvkNumber;
    }

    public void setKvkNumber(String kvkNumber) {
        this.kvkNumber = kvkNumber;
    }

    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(VerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    /**
     * Replaces the external identity reference after a verified Keycloak
     * account was recreated. The service layer guards this operation with
     * verified-email and role checks; exposing a generic public setter would
     * make that security-sensitive intent too easy to miss.
     */
    public void relinkKeycloakSubject(String keycloakSubject) {
        this.keycloakSubject = keycloakSubject;
    }


}


