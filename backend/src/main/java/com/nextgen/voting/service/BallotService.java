package com.nextgen.voting.service;

import com.nextgen.voting.dto.AdminDtos.CandidateResult;
import com.nextgen.voting.dto.AdminDtos.PositionResult;
import com.nextgen.voting.dto.BallotDtos;
import com.nextgen.voting.dto.BallotDtos.CandidateView;
import com.nextgen.voting.dto.BallotDtos.PositionBallot;
import com.nextgen.voting.entity.Candidate;
import com.nextgen.voting.entity.Position;
import com.nextgen.voting.repository.CandidateRepository;
import com.nextgen.voting.repository.PositionRepository;
import com.nextgen.voting.repository.VoteRepository;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Builds the ballot (positions with their candidates) and the results. */
@Service
public class BallotService {

    private final PositionRepository positionRepository;
    private final CandidateRepository candidateRepository;
    private final VoteRepository voteRepository;

    public BallotService(PositionRepository positionRepository, CandidateRepository candidateRepository,
                         VoteRepository voteRepository) {
        this.positionRepository = positionRepository;
        this.candidateRepository = candidateRepository;
        this.voteRepository = voteRepository;
    }

    @Transactional(readOnly = true)
    public List<PositionBallot> ballot() {
        Map<Long, List<CandidateView>> byPosition = candidateRepository.findAllWithPosition().stream()
                .map(CandidateView::from)
                .collect(Collectors.groupingBy(CandidateView::positionId));
        return positionRepository.findAllByOrderByIdAsc().stream()
                .map(p -> new PositionBallot(p.getId(), p.getName(), byPosition.getOrDefault(p.getId(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PositionResult> results() {
        Map<Long, Long> votes = new HashMap<>();
        for (Object[] row : voteRepository.countVotesPerCandidate()) {
            votes.put(((Number) row[0]).longValue(), ((Number) row[1]).longValue());
        }
        Map<Long, List<Candidate>> byPosition = candidateRepository.findAllWithPosition().stream()
                .collect(Collectors.groupingBy(c -> c.getPosition().getId()));

        return positionRepository.findAllByOrderByIdAsc().stream()
                .map(p -> toResult(p, byPosition.getOrDefault(p.getId(), List.of()), votes))
                .toList();
    }

    private PositionResult toResult(Position position, List<Candidate> candidates, Map<Long, Long> votes) {
        List<CandidateResult> rows = candidates.stream()
                .map(c -> new CandidateResult(c.getId(), c.getName(), BallotDtos.toPhotoUrl(c.getPhotoFile()),
                        votes.getOrDefault(c.getId(), 0L)))
                .sorted(Comparator.comparingLong(CandidateResult::votes).reversed()
                        .thenComparing(CandidateResult::name))
                .toList();
        long total = rows.stream().mapToLong(CandidateResult::votes).sum();
        return new PositionResult(position.getId(), position.getName(), total, rows);
    }
}
