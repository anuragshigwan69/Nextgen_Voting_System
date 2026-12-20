package com.nextgen.voting.repository;

import com.nextgen.voting.entity.Vote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface VoteRepository extends JpaRepository<Vote, Long> {

    boolean existsByStudentIdAndPositionId(Long studentId, Long positionId);

    @Query("select v.position.id from Vote v where v.student.id = :studentId")
    List<Long> findPositionIdsVotedBy(Long studentId);

    /** Returns rows of [candidateId, voteCount]. */
    @Query("select v.candidate.id, count(v) from Vote v group by v.candidate.id")
    List<Object[]> countVotesPerCandidate();

    @Query("select count(distinct v.student.id) from Vote v")
    long countDistinctVoters();

    @Modifying
    @Query("delete from Vote v where v.student.id in :studentIds")
    void deleteByStudentIds(List<Long> studentIds);

    @Modifying
    @Query("delete from Vote v where v.candidate.id = :candidateId")
    void deleteByCandidateId(Long candidateId);

    @Modifying
    @Query("delete from Vote v where v.position.id = :positionId")
    void deleteByPositionId(Long positionId);
}
