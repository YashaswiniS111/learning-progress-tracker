package com.lpt.service;

import com.lpt.model.Course;
import com.lpt.repository.CourseRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CourseService {
    private final CourseRepository repo;
    public CourseService(CourseRepository repo) { this.repo = repo; }

    public List<Course> getAll() { return repo.findAll(); }
    public Course getById(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new RuntimeException("Course not found"));
    }
    public Course create(Course c) { return repo.save(c); }
    public Course update(Long id, Course data) {
        Course c = getById(id);
        c.setTitle(data.getTitle());
        c.setDescription(data.getDescription());
        c.setCategory(data.getCategory());
        c.setTotalModules(data.getTotalModules());
        return repo.save(c);
    }
    public void delete(Long id) { repo.deleteById(id); }
    public List<Course> search(String kw) {
        return repo.findByTitleContainingIgnoreCase(kw);
    }
}