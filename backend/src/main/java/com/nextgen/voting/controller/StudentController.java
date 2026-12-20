package com.nextgen.voting.controller;

import com.nextgen.voting.dto.AuthDtos.MessageResponse;
import com.nextgen.voting.dto.StudentDtos.StudentProfile;
import com.nextgen.voting.dto.StudentDtos.VoteRequest;
import com.nextgen.voting.security.AuthUser;
import com.nextgen.voting.service.StudentService;
import com.nextgen.voting.service.VoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Endpoints for logged-in students (ROLE_STUDENT). */
@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;
    private final VoteService voteService;

    public StudentController(StudentService studentService, VoteService voteService) {
        this.studentService = studentService;
        this.voteService = voteService;
    }

    @GetMapping("/me")
    public StudentProfile me(@AuthenticationPrincipal AuthUser user) {
        return studentService.profile(user.id());
    }

    @PostMapping("/votes")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse vote(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody VoteRequest req) {
        voteService.castVote(user.id(), req.candidateId());
        return new MessageResponse("Your vote has been recorded.");
    }
}
