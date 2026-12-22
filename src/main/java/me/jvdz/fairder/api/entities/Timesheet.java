package me.jvdz.fairder.api.entities;

import jakarta.persistence.*;

import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "timesheets")
public class Timesheet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * De vereiste één-op-één-relatie: één dienst levert precies één urenstaat
     * op. De unique constraint op booking_id waarborgt dat ook op
     * databaseniveau, naast de existsByBookingId-check in de service.
     */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false, unique = true)
    private Booking booking;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private int breakMinutes;

    /*
     * Afgeleide waarde, afgerond op 5 minuten. We slaan hem op in plaats van
     * hem telkens te berekenen, zodat het bedrag op de goedgekeurde urenstaat
     * nooit stilletjes kan verschuiven door een latere formule-aanpassing.
     */
    @Column(nullable = false)
    private int workedMinutes;

    @Column(precision = 10, scale = 2)
    private BigDecimal payoutAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TimesheetStatus status;

    @CreationTimestamp private LocalDateTime submittedAt;

    private LocalDateTime reviewedAt;

    protected Timesheet() {
        // JPA heeft een lege constructor nodig om entities uit de database op te bouwen.
    }

    public Timesheet(
            Booking booking,
            LocalDateTime startTime,
            LocalDateTime endTime,
            int breakMinutes,
            int workedMinutes) {
        this.booking = booking;
        this.startTime = startTime;
        this.endTime = endTime;
        this.breakMinutes = breakMinutes;
        this.workedMinutes = workedMinutes;
        this.status = TimesheetStatus.SUBMITTED;
    }

    public Long getId() {
        return id;
    }

    public Booking getBooking() {
        return booking;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public int getBreakMinutes() {
        return breakMinutes;
    }

    public int getWorkedMinutes() {
        return workedMinutes;
    }

    public BigDecimal getPayoutAmount() {
        return payoutAmount;
    }

    public TimesheetStatus getStatus() {
        return status;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void approve(BigDecimal payoutAmount, LocalDateTime reviewedAt) {
        this.status = TimesheetStatus.APPROVED;
        this.payoutAmount = payoutAmount;
        this.reviewedAt = reviewedAt;
    }

    public void reject(LocalDateTime reviewedAt) {
        this.status = TimesheetStatus.REJECTED;
        this.reviewedAt = reviewedAt;
    }

    public void resubmit(
            LocalDateTime startTime, LocalDateTime endTime, int breakMinutes, int workedMinutes) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.breakMinutes = breakMinutes;
        this.workedMinutes = workedMinutes;
        this.status = TimesheetStatus.SUBMITTED;
        this.payoutAmount = null;
        /*
         * Een gecorrigeerde urenstaat wacht opnieuw op beoordeling. De oude
         * reviewedAt zou in de response anders suggereren dat deze versie al
         * beoordeeld is.
         */
        this.reviewedAt = null;
    }
}
