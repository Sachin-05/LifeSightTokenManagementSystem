package com.example.tokensystem.repository;

import com.example.tokensystem.entity.TokenLedger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerRepo extends JpaRepository<TokenLedger, Long> {
}