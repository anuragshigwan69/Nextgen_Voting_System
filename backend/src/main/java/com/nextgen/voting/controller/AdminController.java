package com.nextgen.voting.controller;

import com.nextgen.voting.dto.AdminDtos.*;
import com.nextgen.voting.dto.BallotDtos.CandidateView;
import com.nextgen.voting.dto.BallotDtos.ElectionView;
import com.nextgen.voting.service.AdminService;
import com.nextgen.voting.service.BallotService;
import com.nextgen.voting.service.ElectionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** Endpoints for the admin dashboard (ROLE_ADMIN). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final ElectionService electionService;
    private final BallotService ballotService;

    public AdminController(AdminService adminService, ElectionService electionService, BallotService ballotService) {
        this.adminService = adminService;
        this.electionService = electionService;
        this.ballotService = ballotService;
    }

    @GetMapping("/stats")
    public DashboardStats stats() {
        return adminService.stats();
    }

    // ----- students -----

    @GetMapping("/students")
    public List<StudentView> students(@RequestParam(required = false) String className,
                                      @RequestParam(required = false) String division) {
        return adminService.listStudents(className, division);
    }

    @PostMapping("/students")
    @ResponseStatus(HttpStatus.CREATED)
    public StudentView addStudent(@Valid @RequestBody CreateStudentRequest req) {
        return adminService.addStudent(req);
    }

    @DeleteMapping("/students/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteStudent(@PathVariable Long id) {
        adminService.deleteStudent(id);
    }

    @DeleteMapping("/students")
    public DeletedCount deleteClass(@RequestParam String className, @RequestParam String division) {
        return adminService.deleteClass(className, division);
    }

    // ----- positions -----

    @GetMapping("/positions")
    public List<PositionView> positions() {
        return adminService.listPositions();
    }

    @PostMapping("/positions")
    @ResponseStatus(HttpStatus.CREATED)
    public PositionView addPosition(@Valid @RequestBody PositionRequest req) {
        return adminService.addPosition(req);
    }

    @DeleteMapping("/positions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePosition(@PathVariable Long id) {
        adminService.deletePosition(id);
    }

    // ----- candidates -----

    @GetMapping("/candidates")
    public List<CandidateView> candidates() {
        return adminService.listCandidates();
    }

    @PostMapping(value = "/candidates", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public CandidateView addCandidate(@RequestParam String name,
                                      @RequestParam Long positionId,
                                      @RequestParam(required = false) String description,
                                      @RequestPart(required = false) MultipartFile photo) {
        return adminService.addCandidate(name, description, positionId, photo);
    }

    @DeleteMapping("/candidates/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCandidate(@PathVariable Long id) {
        adminService.deleteCandidate(id);
    }

    // ----- election -----

    @PostMapping("/election/start")
    public ElectionView start() {
        return ElectionView.from(electionService.start());
    }

    @PostMapping("/election/stop")
    public ElectionView stop() {
        return ElectionView.from(electionService.stop());
    }

    @PostMapping("/election/reset")
    public ElectionView reset() {
        return ElectionView.from(electionService.reset());
    }

    @GetMapping("/results")
    public List<PositionResult> results() {
        return ballotService.results();
    }
}
