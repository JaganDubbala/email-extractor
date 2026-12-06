package com.jagan.emailextractor;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class ExtractionRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sourceName;
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExtractedEmail> emails = new ArrayList<>();

    public Long getId() { return id; }
    public String getSourceName() { return sourceName; }
    public void setSourceName(String s) { this.sourceName = s; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<ExtractedEmail> getEmails() { return emails; }
}
