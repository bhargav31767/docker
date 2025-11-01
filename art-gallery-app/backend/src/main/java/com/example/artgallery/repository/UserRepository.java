package com.example.artgallery.repository;

import com.example.artgallery.model.Role;
import com.example.artgallery.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Boolean existsByEmail(String email);
    
    // New method to fetch all users who are sellers
    List<User> findByRole(Role role);
}