package com.nextgen.voting.service;

import com.nextgen.voting.entity.Candidate;
import com.nextgen.voting.entity.Election;
import com.nextgen.voting.entity.Student;
import com.nextgen.voting.entity.Vote;
import com.nextgen.voting.exception.ApiException;
import com.nextgen.voting.repository.CandidateRepository;
import com.nextgen.voting.repository.StudentRepository;
import com.nextgen.voting.repository.VoteRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Records votes. One vote per student per position, only while the election is active. */
@Service
public class VoteService {

    private final ElectionService electionService;
    private final StudentRepository studentRepository;
    private final CandidateRepository candidateRepository;
    private final VoteRepository voteRepository;

    public VoteService(ElectionService electionService, StudentRepository studentRepository,
                       CandidateRepository candidateRepository, VoteRepository voteRepository) {
        this.electionService = electionService;
        this.studentRepository = studentRepository;
        this.candidateRepository = candidateRepository;
        this.voteRepository = voteRepository;
    }

    @Transactional
    public void castVote(Long studentId, Long candidateId) {
        Election election = electionService.current();
        if (!election.isActive()) {
            throw ApiException.conflict("Voting is closed right now.");
        }
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> ApiException.unauthorized("Student account not found. Log in again."));
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> ApiException.notFound("Candidate not found."));
        Long positionId = candidate.getPosition().getId();
        String positionName = candidate.getPosition().getName();

        if (voteRepository.existsByStudentIdAndPositionId(studentId, positionId)) {
            throw ApiException.conflict("You have already voted for " + positionName + ".");
        }
        try {
            voteRepository.saveAndFlush(new Vote(student, candidate));
        } catch (DataIntegrityViolationException e) {
            // Two requests at the same moment: the database unique constraint stopped the second one.
            throw ApiException.conflict("You have already voted for " + positionName + ".");
        }
    }
}
