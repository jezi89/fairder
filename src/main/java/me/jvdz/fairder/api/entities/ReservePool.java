package me.jvdz.fairder.api.entities;

import jakarta.persistence.*;

import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.*;

/** A group of workers who can be considered for reserve-priority matching. */
@Entity
@Table(name = "reserve_pools")
public class ReservePool {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @ManyToMany
    @JoinTable(
            name = "pool_members",
            joinColumns = @JoinColumn(name = "pool_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    private Set<User> members = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employer_id", nullable = false)
    private User employer;

    @CreationTimestamp private LocalDateTime createdAt;

    // 1. Lege constructor — verplicht voor JPA/Hibernate om rijen uit de DB in te laden
    protected ReservePool() {}

    public ReservePool(String name, String description, User employer) {
        this.name = name;
        this.description = description;
        this.employer = employer;
    }

    public User getEmployer() {
        return employer;
    }

    public Set<User> getMembers() {
        return members;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void addMember(User user) {
        if (!hasMember(user.getId())) {
            members.add(user);
        }
    }

    public void removeMember(User user) {
        members.removeIf(member -> Objects.equals(member.getId(), user.getId()));
    }

    public boolean hasMember(Long userId) {
        return members.stream().anyMatch(member -> Objects.equals(member.getId(), userId));
    }
}
