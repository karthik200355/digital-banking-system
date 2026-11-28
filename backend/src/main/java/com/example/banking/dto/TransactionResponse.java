package com.example.banking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(Long id, String type, BigDecimal amount,
                                  String description, LocalDateTime createdAt,
                                  String accountNumber) {}
