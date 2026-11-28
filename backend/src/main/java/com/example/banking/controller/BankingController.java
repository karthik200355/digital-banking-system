package com.example.banking.controller;

import com.example.banking.dto.*;
import com.example.banking.service.BankingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class BankingController {
    private final BankingService bankingService;
    public BankingController(BankingService bankingService) { this.bankingService = bankingService; }

    @GetMapping("/account/me")
    public AccountResponse account(Authentication authentication) {
        return bankingService.getAccount(authentication.getName());
    }

    @GetMapping("/transactions")
    public List<TransactionResponse> transactions(Authentication authentication) {
        return bankingService.getTransactions(authentication.getName());
    }

    @PostMapping("/transactions/transfer")
    public MessageResponse transfer(Authentication authentication, @Valid @RequestBody TransferRequest request) {
        bankingService.transfer(authentication.getName(), request);
        return new MessageResponse("Demo transfer completed");
    }

    public record MessageResponse(String message) {}
}
