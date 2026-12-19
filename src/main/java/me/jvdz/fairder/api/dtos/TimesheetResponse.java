package me.jvdz.fairder.api.dtos;

import me.jvdz.fairder.api.entities.TimesheetStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TimesheetResponse(
        Long id,
        Long bookingId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        int breakMinutes,
        int workedMinutes,
        BigDecimal payoutAmount,
        TimesheetStatus status,
        LocalDateTime submittedAt,
        LocalDateTime reviewedAt
) {
}
