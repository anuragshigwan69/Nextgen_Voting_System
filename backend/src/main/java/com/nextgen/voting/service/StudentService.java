package com.nextgen.voting.service;

import com.nextgen.voting.dto.StudentDtos.StudentProfile;
import com.nextgen.voting.entity.Student;
import com.nextgen.voting.exception.ApiException;
import com.nextgen.voting.repository.StudentRepository;
import com.nextgen.voting.repository.VoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final VoteRepository voteRepository;

    public StudentService(StudentRepository studentRepository, VoteRepository voteRepository) {
        this.studentRepository = studentRepository;
        this.voteRepository = voteRepository;
    }

    @Transactional(readOnly = true)
    public StudentProfile profile(Long studentId) {
        Student s = studentRepository.findById(studentId)
                .orElseThrow(() -> ApiException.unauthorized("Student account not found. Log in again."));
        return new StudentProfile(s.getId(), s.getName(), s.getZprn(), s.getClassName(), s.getDivision(),
                voteRepository.findPositionIdsVotedBy(studentId));
    }
}
