package com.lpt.service;

import com.lpt.model.User;
import com.lpt.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {
    private final UserRepository repo;
    public UserService(UserRepository repo) { this.repo = repo; }

    public List<User> getAll() { return repo.findAll(); }
    public User getById(Long id) {
        return repo.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found"));
    }
    public User create(User u) { return repo.save(u); }
    public User update(Long id, User data) {
        User u = getById(id);
        u.setName(data.getName());
        u.setEmail(data.getEmail());
        u.setRole(data.getRole());
        return repo.save(u);
    }
    public void delete(Long id) { repo.deleteById(id); }
}