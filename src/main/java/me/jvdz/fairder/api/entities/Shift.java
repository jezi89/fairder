package me.jvdz.fairder.api.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "shifts")
public class Shift {

    @Id
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employer_id", nullable = false)
    private User employer;

    /*
     * Every shift belongs to an existing reserve pool. The pool determines
     * which workers can discover the shift; without a pool, a shift cannot be
     * made available to workers.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reserve_pool_id", nullable = false)
    private ReservePool reservePool;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    /*
     * Base hourly rate. BigDecimal with a fixed scale is used for money:
     * float and double can introduce rounding errors into payment amounts.
     */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal baseRate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ShiftStatus status;

    protected Shift() {}

    public Shift(
            User employer,
            ReservePool reservePool,
            String title,
            String location,
            LocalDateTime startTime,
            LocalDateTime endTime,
            BigDecimal baseRate) {
        this.employer = employer;
        this.reservePool = reservePool;
        this.title = title;
        this.location = location;
        this.startTime = startTime;
        this.endTime = endTime;
        this.baseRate = baseRate;
        this.status = ShiftStatus.OPEN;
    }

    public Long getId() {
        return id;
    }

    public User getEmployer() {
        return employer;
    }

    public ReservePool getReservePool() {
        return reservePool;
    }

    public String getTitle() {
        return title;
    }

    public String getLocation() {
        return location;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public BigDecimal getBaseRate() {
        return baseRate;
    }

    public ShiftStatus getStatus() {
        return status;
    }

    public void setStatus(ShiftStatus status) {
        this.status = status;
    }
    // TODO: title, location, startTime, endTime, baseRate: pas toevoegen als we een PUT/PATCH
    // endpoint bouwen om shifts te bewerken (YAGNI).
}
