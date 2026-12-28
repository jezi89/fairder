package me.jvdz.fairder.api.repositories;

import me.jvdz.fairder.api.entities.ReservePool;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservePoolRepository extends JpaRepository<ReservePool, Long> {

    List<ReservePool> findAllByOrderByNameAsc();

    List<ReservePool> findAllByEmployerIdOrderByNameAsc(Long employerId);

    List<ReservePool> findByMembersIdOrderByNameAsc(Long workerId);

    boolean existsByNameIgnoreCase(String name);
}
