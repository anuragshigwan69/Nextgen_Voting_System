package com.nextgen.voting.controller;

import com.nextgen.voting.dto.BallotDtos.ElectionView;
import com.nextgen.voting.dto.BallotDtos.PositionBallot;
import com.nextgen.voting.service.BallotService;
import com.nextgen.voting.service.ElectionService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Information anyone can see without logging in. */
@RestController
@RequestMapping("/api/public")
public class PublicController {

    private final ElectionService electionService;
    private final BallotService ballotService;

    public PublicController(ElectionService electionService, BallotService ballotService) {
        this.electionService = electionService;
        this.ballotService = ballotService;
    }

    @GetMapping("/election")
    public ElectionView election() {
        return ElectionView.from(electionService.current());
    }

    @GetMapping("/ballot")
    public List<PositionBallot> ballot() {
        return ballotService.ballot();
    }
}
