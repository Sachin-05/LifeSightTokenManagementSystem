package com.example.tokensystem.repository;

import com.example.tokensystem.entity.WorkspaceBalance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkspaceBalanceRepo extends JpaRepository<WorkspaceBalance, String> {
}