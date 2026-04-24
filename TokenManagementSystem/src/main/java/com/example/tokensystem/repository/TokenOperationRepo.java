package com.example.tokensystem.repository;

import com.example.tokensystem.entity.TokenOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TokenOperationRepo extends JpaRepository<TokenOperation, String> {
    Optional<TokenOperation> findByIdempotencyKey(String key);
}