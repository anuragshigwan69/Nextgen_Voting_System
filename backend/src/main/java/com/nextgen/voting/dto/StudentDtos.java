package com.nextgen.voting.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public final class StudentDtos {

    private StudentDtos() { }

    public record StudentProfile(Long id, String name, String zprn, String className, String division,
                                 List<Long> votedPositionIds) { }

    public record VoteRequest(@NotNull Long candidateId) { }
}
