package com.lpt.service;

import com.lpt.model.*;
import com.lpt.repository.*;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ProgressService {
    private final ProgressRepository progressRepo;
    private final UserRepository userRepo;
    private final CourseRepository courseRepo;

    public ProgressService(ProgressRepository progressRepo,
                           UserRepository userRepo,
                           CourseRepository courseRepo) {
        this.progressRepo = progressRepo;
        this.userRepo     = userRepo;
        this.courseRepo   = courseRepo;
    }

    public List<Progress> getAll() { return progressRepo.findAll(); }

    public List<Progress> getByUser(Long userId) {
        return progressRepo.findByUserId(userId);
    }

    public Progress enroll(Long userId, Long courseId) {
        User u = userRepo.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
        Course c = courseRepo.findById(courseId)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        Progress p = new Progress();
        p.setUser(u);
        p.setCourse(c);
        return progressRepo.save(p);
    }

    public Progress update(Long id, Integer modules, Double score, String status) {
        Progress p = progressRepo.findById(id)
            .orElseThrow(() -> new RuntimeException("Progress not found"));
        p.setCompletedModules(modules);
        p.setScore(score);
        p.setStatus(status);
        p.setLastAccessed(LocalDateTime.now());
        return progressRepo.save(p);
    }

    public Map<String, Object> summary(Long userId) {
        List<Progress> all = progressRepo.findByUserId(userId);
        Long completed = progressRepo.countCompletedByUserId(userId);
        Double avg     = progressRepo.findAvgScoreByUserId(userId);
        long inProgress = all.stream()
            .filter(p -> "IN_PROGRESS".equals(p.getStatus())).count();
        Map<String, Object> map = new HashMap<>();
        map.put("total_enrolled", all.size());
        map.put("completed",      completed != null ? completed : 0);
        map.put("in_progress",    inProgress);
        map.put("avg_score",      avg != null ? Math.round(avg * 100.0) / 100.0 : 0);
        return map;
    }
}