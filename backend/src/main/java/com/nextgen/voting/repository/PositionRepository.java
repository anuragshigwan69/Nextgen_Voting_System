package com.nextgen.voting.repository;

import com.nextgen.voting.entity.Position;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PositionRepository extends JpaRepository<Position, Long> {
    boolean existsByNameIgnoreCase(String name);
    List<Position> findAllByOrderByIdAsc();
}
