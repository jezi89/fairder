package me.jvdz.fairder.api.mappers;

import me.jvdz.fairder.api.dtos.PoolMemberResponse;
import me.jvdz.fairder.api.dtos.ReservePoolResponse;
import me.jvdz.fairder.api.entities.ReservePool;
import me.jvdz.fairder.api.entities.User;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ReservePoolMapper {
    public ReservePoolResponse toResponse(ReservePool pool) {
        List<PoolMemberResponse> members = pool.getMembers().stream()
                .sorted(Comparator.comparing(User::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(member -> new PoolMemberResponse(member.getId(), member.getDisplayName()))
                .toList();
        return new ReservePoolResponse(
                pool.getId(),
                pool.getName(),
                pool.getDescription(),
                pool.getEmployer().getId(),
                pool.getEmployer().getDisplayName(),
                members,
                pool.getCreatedAt()
        );
    }
}
