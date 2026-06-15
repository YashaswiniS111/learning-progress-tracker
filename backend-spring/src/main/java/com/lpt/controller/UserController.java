package com.lpt.controller;

import com.lpt.model.User;
import com.lpt.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService svc;
    public UserController(UserService svc) { this.svc = svc; }

    @GetMapping         public List<User> getAll() { return svc.getAll(); }
    @GetMapping("/{id}") public ResponseEntity<User> getById(@PathVariable Long id) {
        return ResponseEntity.ok(svc.getById(id));
    }
    @PostMapping        public ResponseEntity<User> create(@RequestBody User u) {
        return ResponseEntity.ok(svc.create(u));
    }
    @PutMapping("/{id}") public ResponseEntity<User> update(
            @PathVariable Long id, @RequestBody User u) {
        return ResponseEntity.ok(svc.update(id, u));
    }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) {
        svc.delete(id); return ResponseEntity.noContent().build();
    }
}