package com.mediaforge.backend.feature.auth.repository;

import com.mediaforge.backend.feature.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data access for User entities.
 * No business/service logic here — Spring Data JPA method derivation only.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}