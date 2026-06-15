package com.lpt.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "progress",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id","course_id"}))
public class Progress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "completed_modules")
    private Integer completedModules = 0;

    @Column(length = 50)
    private String status = "NOT_STARTED";

    private Double score = 0.0;

    @Column(name = "last_accessed")
    private LocalDateTime lastAccessed = LocalDateTime.now();

    public Progress() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
    public Integer getCompletedModules() { return completedModules; }
    public void setCompletedModules(Integer v) { this.completedModules = v; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
    public LocalDateTime getLastAccessed() { return lastAccessed; }
    public void setLastAccessed(LocalDateTime v) { this.lastAccessed = v; }
}