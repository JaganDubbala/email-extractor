package com.jagan.emailextractor;

import jakarta.persistence.*;

@Entity
public class ExtractedEmail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String address;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id")
    private ExtractionRequest request;

    public Long getId() { return id; }
    public String getAddress() { return address; }
    public void setAddress(String a) { this.address = a; }
    public ExtractionRequest getRequest() { return request; }
    public void setRequest(ExtractionRequest r) { this.request = r; }
}