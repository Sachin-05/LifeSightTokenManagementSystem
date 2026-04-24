package com.example.tokensystem.controller;

import com.example.tokensystem.entity.TokenOperation;
import com.example.tokensystem.service.TokenService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tokens")
public class TokenController {

    private final TokenService service;

    public TokenController(TokenService service) {
        this.service = service;
    }

    @PostMapping("/reserve")
    public TokenOperation reserve(@RequestParam String workspaceId,
                                  @RequestParam long amount,
                                  @RequestHeader("Idempotency-Key") String key) {
        return service.reserve(workspaceId, amount, key);
    }

    @PostMapping("/commit")
    public TokenOperation commit(@RequestParam String operationId) {
        return service.commit(operationId);
    }

    @PostMapping("/refund")
    public TokenOperation refund(@RequestParam String operationId) {
        return service.refund(operationId);
    }
}