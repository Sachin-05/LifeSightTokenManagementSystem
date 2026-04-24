package com.example.tokensystem.service;

import com.example.tokensystem.entity.*;
import com.example.tokensystem.event.EventPublisher;
import com.example.tokensystem.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class TokenService {

    private final WorkspaceBalanceRepo balanceRepo;
    private final TokenOperationRepo operationRepo;
    private final LedgerRepo ledgerRepo;
    private final EventPublisher publisher;

    public TokenService(WorkspaceBalanceRepo balanceRepo,
                        TokenOperationRepo operationRepo,
                        LedgerRepo ledgerRepo,
                        EventPublisher publisher) {
        this.balanceRepo = balanceRepo;
        this.operationRepo = operationRepo;
        this.ledgerRepo = ledgerRepo;
        this.publisher = publisher;
    }

    @Transactional
    public TokenOperation reserve(String workspaceId, long amount, String key) {

        if (operationRepo.findByIdempotencyKey(key).isPresent()) {
            return operationRepo.findByIdempotencyKey(key).get();
        }

        WorkspaceBalance balance = balanceRepo.findById(workspaceId)
                .orElseThrow();

        if (balance.getAvailableBalance() < amount)
            throw new RuntimeException("Insufficient balance");

        balance.setAvailableBalance(balance.getAvailableBalance() - amount);
        balance.setReservedBalance(balance.getReservedBalance() + amount);

        TokenOperation op = new TokenOperation();
        op.setOperationId(UUID.randomUUID().toString());
        op.setWorkspaceId(workspaceId);
        op.setAmount(amount);
        op.setStatus(OperationStatus.RESERVED);
        op.setIdempotencyKey(key);
        op.setCreatedAt(LocalDateTime.now());
        op.setUpdatedAt(LocalDateTime.now());

        balanceRepo.save(balance);
        operationRepo.save(op);

        saveLedger(op.getOperationId(), LedgerType.RESERVE, amount);
        publisher.publish("TOKEN_RESERVED", op);

        return op;
    }

    @Transactional
    public TokenOperation commit(String operationId) {

        TokenOperation op = operationRepo.findById(operationId).orElseThrow();

        WorkspaceBalance balance = balanceRepo.findById(op.getWorkspaceId()).orElseThrow();

        balance.setReservedBalance(balance.getReservedBalance() - op.getAmount());

        op.setStatus(OperationStatus.COMMITTED);
        op.setUpdatedAt(LocalDateTime.now());

        balanceRepo.save(balance);
        operationRepo.save(op);

        saveLedger(operationId, LedgerType.COMMIT, op.getAmount());
        publisher.publish("TOKEN_COMMITTED", op);

        return op;
    }

    @Transactional
    public TokenOperation refund(String operationId) {

        TokenOperation op = operationRepo.findById(operationId).orElseThrow();
        if (op.getStatus() != OperationStatus.RESERVED) {
            throw new RuntimeException("Only RESERVED can be committed");
        }
        WorkspaceBalance balance = balanceRepo.findById(op.getWorkspaceId()).orElseThrow();

        balance.setReservedBalance(balance.getReservedBalance() - op.getAmount());
        balance.setAvailableBalance(balance.getAvailableBalance() + op.getAmount());

        op.setStatus(OperationStatus.REFUNDED);
        op.setUpdatedAt(LocalDateTime.now());

        balanceRepo.save(balance);
        operationRepo.save(op);

        saveLedger(operationId, LedgerType.REFUND, op.getAmount());
        publisher.publish("TOKEN_REFUNDED", op);

        return op;
    }

    private void saveLedger(String opId, LedgerType type, long amount) {
        TokenLedger ledger = new TokenLedger();
        ledger.setOperationId(opId);
        ledger.setType(type);
        ledger.setAmount(amount);
        ledger.setTimestamp(LocalDateTime.now());
        ledgerRepo.save(ledger);
    }
}