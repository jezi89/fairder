package me.jvdz.fairder.api.repositories;

import me.jvdz.fairder.api.entities.Shift;
import me.jvdz.fairder.api.entities.ShiftStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShiftRepository extends JpaRepository<Shift, Long> {
    List<Shift> findByEmployerIdOrderByStartTimeDesc(Long employerId);

    List<Shift> findByReservePoolIdAndStatusOrderByStartTimeAsc(
            Long reservePoolId, ShiftStatus status);

    boolean existsByReservePoolId(Long reservePoolId);
}
