package com.nextgen.voting.repository;

import com.nextgen.voting.entity.Candidate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {

    @Query("select c from Candidate c join fetch c.position order by c.position.id, c.name")
    List<Candidate> findAllWithPosition();

    List<Candidate> findByPositionId(Long positionId);
}
