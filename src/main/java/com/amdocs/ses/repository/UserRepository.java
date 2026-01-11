package com.amdocs.ses.repository;

import com.amdocs.ses.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailAndPassword(String email, String password);
    Optional<User> findById(Long userId);  // Correct method signature based on the field name
}
