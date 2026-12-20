package com.nextgen.voting.service;

import com.nextgen.voting.entity.Election;
import com.nextgen.voting.exception.ApiException;
import com.nextgen.voting.repository.CandidateRepository;
import com.nextgen.voting.repository.ElectionRepository;
import com.nextgen.voting.repository.VoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Starts, stops and resets the election. */
@Service
public class ElectionService {

    private final ElectionRepository electionRepository;
    private final CandidateRepository candidateRepository;
    private final VoteRepository voteRepository;

    public ElectionService(ElectionRepository electionRepository, CandidateRepository candidateRepository,
                           VoteRepository voteRepository) {
        this.electionRepository = electionRepository;
        this.candidateRepository = candidateRepository;
        this.voteRepository = voteRepository;
    }

    @Transactional
    public Election current() {
        return electionRepository.findById(Election.SINGLETON_ID)
                .orElseGet(() -> electionRepository.save(new Election()));
    }

    @Transactional
    public Election start() {
        if (candidateRepository.count() == 0) {
            throw ApiException.conflict("Add at least one candidate before starting the election.");
        }
        Election election = current();
        election.start();
        return election;
    }

    @Transactional
    public Election stop() {
        Election election = current();
        election.stop();
        return election;
    }

    /** Stops the election and deletes every vote. */
    @Transactional
    public Election reset() {
        Election election = current();
        election.reset();
        voteRepository.deleteAllInBatch();
        return election;
    }

    /** Some admin changes would corrupt a running election, so they are only allowed while it is stopped. */
    @Transactional(readOnly = true)
    public void requireInactive(String action) {
        electionRepository.findById(Election.SINGLETON_ID).ifPresent(e -> {
            if (e.isActive()) {
                throw ApiException.conflict("Stop the election before you " + action + ".");
            }
        });
    }
}
