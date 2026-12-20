package com.nextgen.voting.entity;

import jakarta.persistence.*;
import java.time.Instant;

/** A student voter. Maps to the "students" table. */
@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    /** College PRN (permanent registration number), used to log in. */
    @Column(nullable = false, unique = true, length = 30)
    private String zprn;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /** BCrypt hash, never the plain password. */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "class_name", nullable = false, length = 30)
    private String className;

    @Column(nullable = false, length = 10)
    private String division;

    /** True once the student has confirmed their email with an OTP. */
    @Column(nullable = false)
    private boolean verified;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getZprn() { return zprn; }
    public void setZprn(String zprn) { this.zprn = zprn; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    public String getDivision() { return division; }
    public void setDivision(String division) { this.division = division; }
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }
    public Instant getCreatedAt() { return createdAt; }
}
