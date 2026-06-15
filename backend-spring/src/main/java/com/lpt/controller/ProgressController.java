package com.lpt.controller;

import com.lpt.model.Progress;
import com.lpt.service.ProgressService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {
    private final ProgressService svc;
    public ProgressController(ProgressService svc) { this.svc = svc; }

    @GetMapping
    public List<Progress> getAll() { return svc.getAll(); }

    @GetMapping("/user/{uid}")
    public List<Progress> getByUser(@PathVariable Long uid) {
        return svc.getByUser(uid);
    }

    @GetMapping("/user/{uid}/summary")
    public ResponseEntity<Map<String, Object>> summary(@PathVariable Long uid) {
        return ResponseEntity.ok(svc.summary(uid));
    }

    @PostMapping("/enroll")
    public ResponseEntity<Progress> enroll(
            @RequestParam Long userId, @RequestParam Long courseId) {
        return ResponseEntity.ok(svc.enroll(userId, courseId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Progress> update(
            @PathVariable Long id,
            @RequestParam Integer completedModules,
            @RequestParam Double score,
            @RequestParam String status) {
        return ResponseEntity.ok(svc.update(id, completedModules, score, status));
    }
}