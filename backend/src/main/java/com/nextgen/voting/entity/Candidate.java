package com.nextgen.voting.entity;

import jakarta.persistence.*;

/** A student standing for one position. */
@Entity
@Table(name = "candidates")
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    /** File name of the uploaded photo inside the uploads folder, or null. */
    @Column(name = "photo_file")
    private String photoFile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "position_id", nullable = false)
    private Position position;

    protected Candidate() { }

    public Candidate(String name, String description, String photoFile, Position position) {
        this.name = name;
        this.description = description;
        this.photoFile = photoFile;
        this.position = position;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getPhotoFile() { return photoFile; }
    public Position getPosition() { return position; }
}
