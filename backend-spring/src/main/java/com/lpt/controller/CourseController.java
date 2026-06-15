package com.lpt.controller;

import com.lpt.model.Course;
import com.lpt.service.CourseService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {
    private final CourseService svc;
    public CourseController(CourseService svc) { this.svc = svc; }

    @GetMapping          public List<Course> getAll() { return svc.getAll(); }
    @GetMapping("/search") public List<Course> search(@RequestParam String q) {
        return svc.search(q);
    }
    @GetMapping("/{id}") public ResponseEntity<Course> getById(@PathVariable Long id) {
        return ResponseEntity.ok(svc.getById(id));
    }
    @PostMapping         public ResponseEntity<Course> create(@RequestBody Course c) {
        return ResponseEntity.ok(svc.create(c));
    }
    @PutMapping("/{id}") public ResponseEntity<Course> update(
            @PathVariable Long id, @RequestBody Course c) {
        return ResponseEntity.ok(svc.update(id, c));
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {
        svc.delete(id); return ResponseEntity.noContent().build();
    }
}