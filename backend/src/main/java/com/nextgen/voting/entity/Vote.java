package com.nextgen.voting.entity;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * One student's vote for one position.
 * The unique constraint makes the database itself reject a second vote for the same
 * position, even if two requests arrive at the same moment.
 */
@Entity
@Table(name = "votes",
       uniqueConstraints = @UniqueConstraint(name = "uk_vote_student_position",
                                             columnNames = {"student_id", "position_id"}))
public class Vote {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "candidate_id", nullable = false)
    private Candidate candidate;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "position_id", nullable = false)
    private Position position;

    @Column(name = "cast_at", nullable = false)
    private Instant castAt = Instant.now();

    protected Vote() { }

    public Vote(Student student, Candidate candidate) {
        this.student = student;
        this.candidate = candidate;
        this.position = candidate.getPosition();
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public Candidate getCandidate() { return candidate; }
    public Position getPosition() { return position; }
    public Instant getCastAt() { return castAt; }
}
