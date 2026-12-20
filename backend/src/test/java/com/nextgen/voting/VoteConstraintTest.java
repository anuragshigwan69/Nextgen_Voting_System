package com.nextgen.voting;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.nextgen.voting.entity.Candidate;
import com.nextgen.voting.entity.Position;
import com.nextgen.voting.entity.Student;
import com.nextgen.voting.entity.Vote;
import com.nextgen.voting.support.IntegrationTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * Proves the database itself blocks a double vote, so two requests arriving at the
 * same moment can never both be saved.
 */
class VoteConstraintTest extends IntegrationTestBase {

    @Test
    void databaseRejectsTwoVotesFromOneStudentForOnePosition() {
        Position president = positionRepository.save(new Position("President"));
        Candidate a = candidateRepository.save(new Candidate("A", null, null, president));
        Candidate b = candidateRepository.save(new Candidate("B", null, null, president));
        Student s = new Student();
        s.setName("Test");
        s.setZprn("Z1");
        s.setEmail("s1@example.com");
        s.setClassName("TE");
        s.setDivision("A");
        s.setPasswordHash("x");
        s.setVerified(true);
        Student student = studentRepository.save(s);

        voteRepository.saveAndFlush(new Vote(student, a));

        assertThatThrownBy(() -> voteRepository.saveAndFlush(new Vote(student, b)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
