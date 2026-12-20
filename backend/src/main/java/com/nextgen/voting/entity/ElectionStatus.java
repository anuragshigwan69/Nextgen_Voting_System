package com.nextgen.voting.entity;

public enum ElectionStatus {
    /** Voting is closed (before it starts, or after the admin stops it). */
    INACTIVE,
    /** Students can vote. */
    ACTIVE
}
