package com.example.service;

import com.example.entity.AppUser;
import com.example.repository.AppUserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AppUserService {

    private final AppUserRepository repo;

    public AppUserService(AppUserRepository repo) { this.repo = repo; }

    public Optional<AppUser> findByUsername(String username) {
        return repo.findByUsername(username);
    }

    public Optional<AppUser> findById(Long id) {
        return repo.findById(id);
    }
}
