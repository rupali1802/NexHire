package com.talentbridge.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "interview_feedback")
public class InterviewFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", nullable = false)
    private Application application;

    private int technicalScore; // 1-5
    private int communicationScore; // 1-5
    private int cultureFitScore; // 1-5

    @Column(columnDefinition = "TEXT")
    private String notes;

    public InterviewFeedback() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Application getApplication() { return application; }
    public void setApplication(Application application) { this.application = application; }
    public int getTechnicalScore() { return technicalScore; }
    public void setTechnicalScore(int technicalScore) { this.technicalScore = technicalScore; }
    public int getCommunicationScore() { return communicationScore; }
    public void setCommunicationScore(int communicationScore) { this.communicationScore = communicationScore; }
    public int getCultureFitScore() { return cultureFitScore; }
    public void setCultureFitScore(int cultureFitScore) { this.cultureFitScore = cultureFitScore; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public double getAverageScore() {
        return (technicalScore + communicationScore + cultureFitScore) / 3.0;
    }
}
