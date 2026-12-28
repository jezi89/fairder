package me.jvdz.fairder.api.dtos;

import java.time.LocalDateTime;
import java.util.List;

public record ReservePoolResponse(Long id, String name, String description, Long EmployerId, String employerName, List<PoolMemberResponse> members, LocalDateTime createdAt) {}
