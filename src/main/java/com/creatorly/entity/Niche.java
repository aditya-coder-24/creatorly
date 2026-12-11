package com.creatorly.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "niches")
public class Niche {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "niche_name", nullable = false, unique = true, length = 80)
    private String nicheName;

    @Column(name = "description", length = 255)
    private String description;

    public Niche() {}
    public Niche(String nicheName, String description) {
        this.nicheName = nicheName;
        this.description = description;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNicheName() { return nicheName; }
    public void setNicheName(String nicheName) { this.nicheName = nicheName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
