package com.billing.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.billing.entity.User;
import java.util.List;
import com.billing.enums.Role;
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
    List<User> findByRole(Role role);
}