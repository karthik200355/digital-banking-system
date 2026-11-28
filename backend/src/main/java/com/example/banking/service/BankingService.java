package com.example.banking.service;

import com.example.banking.dto.*;
import com.example.banking.model.*;
import com.example.banking.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.List;

@Service
public class BankingService {
    private final CustomerRepository customers;
    private final BankAccountRepository accounts;
    private final BankTransactionRepository transactions;

    public BankingService(CustomerRepository customers, BankAccountRepository accounts,
                          BankTransactionRepository transactions) {
        this.customers = customers; this.accounts = accounts; this.transactions = transactions;
    }

    public AccountResponse getAccount(String email) {
        Customer customer = getCustomer(email);
        BankAccount account = accounts.findAllByCustomerId(customer.getId()).stream().findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));
        return toAccountResponse(account);
    }

    public List<TransactionResponse> getTransactions(String email) {
        Customer customer = getCustomer(email);
        return transactions.findTop50ByAccountCustomerIdOrderByCreatedAtDesc(customer.getId())
            .stream().map(t -> new TransactionResponse(t.getId(), t.getType(), t.getAmount(),
                t.getDescription(), t.getCreatedAt(), t.getAccount().getAccountNumber())).toList();
    }

    @Transactional
    public void transfer(String email, TransferRequest request) {
        Customer customer = getCustomer(email);
        if (request.fromAccountId().equals(request.toAccountId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose two different accounts");

        BankAccount from = accounts.findByIdAndCustomerId(request.fromAccountId(), customer.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Source account not found"));
        BankAccount to = accounts.findByIdAndCustomerId(request.toAccountId(), customer.getId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destination account not found"));

        BigDecimal amount = request.amount();
        if (amount == null || amount.scale() > 2 || amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive with at most 2 decimals");
        if (from.getBalance().compareTo(amount) < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient demo balance");

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        accounts.save(from); accounts.save(to);

        String description = (request.description() == null || request.description().isBlank())
            ? "Demo transfer" : request.description().trim();

        BankTransaction debit = new BankTransaction();
        debit.setAccount(from); debit.setType("TRANSFER_OUT"); debit.setAmount(amount.negate());
        debit.setDescription(description + " (to " + to.getAccountNumber() + ")");
        transactions.save(debit);

        BankTransaction credit = new BankTransaction();
        credit.setAccount(to); credit.setType("TRANSFER_IN"); credit.setAmount(amount);
        credit.setDescription(description + " (from " + from.getAccountNumber() + ")");
        transactions.save(credit);
    }

    private Customer getCustomer(String email) {
        return customers.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found"));
    }

    private AccountResponse toAccountResponse(BankAccount a) {
        return new AccountResponse(a.getId(), a.getAccountNumber(), a.getBalance(), a.getCurrency());
    }
}
