package com.nextgen.voting.dto;

import com.nextgen.voting.entity.Student;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public final class AdminDtos {

    private AdminDtos() { }

    public record StudentView(Long id, String name, String zprn, String email, String className,
                              String division, boolean verified) {
        public static StudentView from(Student s) {
            return new StudentView(s.getId(), s.getName(), s.getZprn(), s.getEmail(), s.getClassName(),
                    s.getDivision(), s.isVerified());
        }
    }

    public record CreateStudentRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 30) String zprn,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(max = 30) String className,
            @NotBlank @Size(max = 10) String division,
            @NotBlank @Size(min = 8, max = 72) String password) { }

    public record PositionRequest(@NotBlank @Size(max = 100) String name) { }

    public record PositionView(Long id, String name, long candidateCount) { }

    public record CandidateResult(Long id, String name, String photoUrl, long votes) { }

    public record PositionResult(Long positionId, String positionName, long totalVotes,
                                 List<CandidateResult> candidates) { }

    public record DashboardStats(long students, long verifiedStudents, long voters, long positions,
                                 long candidates, String electionStatus) { }

    public record DeletedCount(int deleted) { }
}
