package com.example.jobconnect.repository.jpa;

import com.example.jobconnect.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {


    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
    Optional<User> findByUsername(String username);

}
