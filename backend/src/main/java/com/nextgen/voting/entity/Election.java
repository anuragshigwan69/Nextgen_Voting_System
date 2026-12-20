package com.nextgen.voting.entity;

import jakarta.persistence.*;
import java.time.Instant;

/** The single election this system runs. There is always exactly one row, with id 1. */
@Entity
@Table(name = "election")
public class Election {

    public static final long SINGLETON_ID = 1L;

    @Id
    private Long id = SINGLETON_ID;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ElectionStatus status = ElectionStatus.INACTIVE;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "stopped_at")
    private Instant stoppedAt;

    public Long getId() { return id; }
    public ElectionStatus getStatus() { return status; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getStoppedAt() { return stoppedAt; }

    public boolean isActive() { return status == ElectionStatus.ACTIVE; }

    public void start() {
        status = ElectionStatus.ACTIVE;
        startedAt = Instant.now();
        stoppedAt = null;
    }

    public void stop() {
        status = ElectionStatus.INACTIVE;
        stoppedAt = Instant.now();
    }

    public void reset() {
        status = ElectionStatus.INACTIVE;
        startedAt = null;
        stoppedAt = null;
    }
}
