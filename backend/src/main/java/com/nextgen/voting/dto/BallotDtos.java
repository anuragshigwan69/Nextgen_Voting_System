package com.nextgen.voting.dto;

import com.nextgen.voting.entity.Candidate;
import com.nextgen.voting.entity.Election;
import java.time.Instant;
import java.util.List;

/** Read-only views of the election and candidates, used by the public and student pages. */
public final class BallotDtos {

    private BallotDtos() { }

    public record ElectionView(String status, Instant startedAt, Instant stoppedAt) {
        public static ElectionView from(Election e) {
            return new ElectionView(e.getStatus().name(), e.getStartedAt(), e.getStoppedAt());
        }
    }

    public record CandidateView(Long id, String name, String description, String photoUrl,
                                Long positionId, String positionName) {
        public static CandidateView from(Candidate c) {
            return new CandidateView(c.getId(), c.getName(), c.getDescription(), toPhotoUrl(c.getPhotoFile()),
                    c.getPosition().getId(), c.getPosition().getName());
        }
    }

    public record PositionBallot(Long id, String name, List<CandidateView> candidates) { }

    public static String toPhotoUrl(String photoFile) {
        return photoFile == null ? null : "/uploads/" + photoFile;
    }
}
