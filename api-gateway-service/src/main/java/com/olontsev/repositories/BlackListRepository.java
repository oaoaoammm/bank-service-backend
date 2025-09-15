package com.olontsev.repositories;

import com.olontsev.entities.BlacklistedToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BlackListRepository extends JpaRepository<BlacklistedToken, String> {
    Optional<Object> findByToken(String token);

    boolean existsByToken(String jwtToken);
}
