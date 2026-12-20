package com.nextgen.voting.service;

import com.nextgen.voting.dto.AdminDtos.*;
import com.nextgen.voting.dto.BallotDtos.CandidateView;
import com.nextgen.voting.entity.Candidate;
import com.nextgen.voting.entity.Position;
import com.nextgen.voting.entity.Student;
import com.nextgen.voting.exception.ApiException;
import com.nextgen.voting.repository.CandidateRepository;
import com.nextgen.voting.repository.PositionRepository;
import com.nextgen.voting.repository.StudentRepository;
import com.nextgen.voting.repository.VoteRepository;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/** Everything the admin dashboard can do with students, positions and candidates. */
@Service
public class AdminService {

    private final StudentRepository studentRepository;
    private final PositionRepository positionRepository;
    private final CandidateRepository candidateRepository;
    private final VoteRepository voteRepository;
    private final ElectionService electionService;
    private final FileStorageService fileStorage;
    private final PasswordEncoder passwordEncoder;

    public AdminService(StudentRepository studentRepository, PositionRepository positionRepository,
                        CandidateRepository candidateRepository, VoteRepository voteRepository,
                        ElectionService electionService, FileStorageService fileStorage,
                        PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.positionRepository = positionRepository;
        this.candidateRepository = candidateRepository;
        this.voteRepository = voteRepository;
        this.electionService = electionService;
        this.fileStorage = fileStorage;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- dashboard ----------

    @Transactional
    public DashboardStats stats() {
        return new DashboardStats(studentRepository.count(), studentRepository.countByVerifiedTrue(),
                voteRepository.countDistinctVoters(), positionRepository.count(), candidateRepository.count(),
                electionService.current().getStatus().name());
    }

    // ---------- students ----------

    @Transactional(readOnly = true)
    public List<StudentView> listStudents(String className, String division) {
        List<Student> students = (blank(className) || blank(division))
                ? studentRepository.findAllByOrderByClassNameAscDivisionAscNameAsc()
                : studentRepository.findByClassNameIgnoreCaseAndDivisionIgnoreCase(className.trim(), division.trim());
        return students.stream().map(StudentView::from).toList();
    }

    /** Students added by the admin are already verified; they log in with ZPRN, password and OTP. */
    @Transactional
    public StudentView addStudent(CreateStudentRequest req) {
        String email = AuthService.normalizeEmail(req.email());
        if (studentRepository.existsByZprn(req.zprn().trim())) {
            throw ApiException.conflict("This ZPRN is already registered.");
        }
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("This email is already registered.");
        }
        Student s = new Student();
        s.setName(req.name().trim());
        s.setZprn(req.zprn().trim());
        s.setEmail(email);
        s.setClassName(req.className().trim());
        s.setDivision(req.division().trim().toUpperCase(Locale.ROOT));
        s.setPasswordHash(passwordEncoder.encode(req.password()));
        s.setVerified(true);
        return StudentView.from(studentRepository.save(s));
    }

    @Transactional
    public void deleteStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Student not found."));
        voteRepository.deleteByStudentIds(List.of(student.getId()));
        studentRepository.delete(student);
    }

    /** Removes a whole class/division, for example after they graduate. */
    @Transactional
    public DeletedCount deleteClass(String className, String division) {
        if (blank(className) || blank(division)) {
            throw ApiException.badRequest("Class and division are required.");
        }
        electionService.requireInactive("remove a whole class");
        List<Student> students = studentRepository.findByClassNameIgnoreCaseAndDivisionIgnoreCase(className.trim(), division.trim());
        if (!students.isEmpty()) {
            voteRepository.deleteByStudentIds(students.stream().map(Student::getId).toList());
            studentRepository.deleteAllInBatch(students);
        }
        return new DeletedCount(students.size());
    }

    // ---------- positions ----------

    @Transactional(readOnly = true)
    public List<PositionView> listPositions() {
        Map<Long, Long> counts = candidateRepository.findAllWithPosition().stream()
                .collect(Collectors.groupingBy(c -> c.getPosition().getId(), Collectors.counting()));
        return positionRepository.findAllByOrderByIdAsc().stream()
                .map(p -> new PositionView(p.getId(), p.getName(), counts.getOrDefault(p.getId(), 0L)))
                .toList();
    }

    @Transactional
    public PositionView addPosition(PositionRequest req) {
        String name = req.name().trim();
        if (positionRepository.existsByNameIgnoreCase(name)) {
            throw ApiException.conflict("A position with this name already exists.");
        }
        Position p = positionRepository.save(new Position(name));
        return new PositionView(p.getId(), p.getName(), 0);
    }

    @Transactional
    public void deletePosition(Long id) {
        electionService.requireInactive("delete a position");
        Position position = positionRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Position not found."));
        voteRepository.deleteByPositionId(id);
        List<Candidate> candidates = candidateRepository.findByPositionId(id);
        candidates.forEach(c -> fileStorage.delete(c.getPhotoFile()));
        candidateRepository.deleteAllInBatch(candidates);
        positionRepository.delete(position);
    }

    // ---------- candidates ----------

    @Transactional(readOnly = true)
    public List<CandidateView> listCandidates() {
        return candidateRepository.findAllWithPosition().stream().map(CandidateView::from).toList();
    }

    @Transactional
    public CandidateView addCandidate(String name, String description, Long positionId, MultipartFile photo) {
        if (blank(name)) {
            throw ApiException.badRequest("Candidate name is required.");
        }
        Position position = positionRepository.findById(positionId)
                .orElseThrow(() -> ApiException.notFound("Position not found."));
        String photoFile = fileStorage.storeImage(photo);
        String desc = blank(description) ? null : description.trim();
        Candidate saved = candidateRepository.save(new Candidate(name.trim(), desc, photoFile, position));
        return CandidateView.from(saved);
    }

    @Transactional
    public void deleteCandidate(Long id) {
        electionService.requireInactive("delete a candidate");
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Candidate not found."));
        voteRepository.deleteByCandidateId(id);
        fileStorage.delete(candidate.getPhotoFile());
        candidateRepository.delete(candidate);
    }

    private static boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
