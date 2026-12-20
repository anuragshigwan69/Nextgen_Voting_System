package com.nextgen.voting.entity;

import jakarta.persistence.*;

/** A post that candidates stand for, e.g. "President" or "Class Representative". */
@Entity
@Table(name = "positions")
public class Position {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    protected Position() { }

    public Position(String name) { this.name = name; }

    public Long getId() { return id; }
    public String getName() { return name; }
}
