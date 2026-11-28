package com.example.banking.service;

import com.example.banking.dto.*;
import com.example.banking.model.*;
import com.example.banking.repository.*;
import com.example.banking.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.util.UUID;

@Service
public class AuthService {
    private final CustomerRepository customers;
    private final BankAccountRepository accounts;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(CustomerRepository customers, BankAccountRepository accounts,
                       PasswordEncoder encoder, AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.customers = customers; this.accounts = accounts; this.encoder = encoder;
        this.authenticationManager = authenticationManager; this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (customers.existsByEmail(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");

        Customer customer = new Customer();
        customer.setFullName(request.fullName().trim());
        customer.setEmail(email);
        customer.setPassword(encoder.encode(request.password()));
        customers.save(customer);

        BankAccount account = new BankAccount();
        account.setCustomer(customer);
        account.setAccountNumber("DB" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        account.setBalance(new BigDecimal("10000.00")); // Clearly labelled demo opening balance.
        accounts.save(account);

        var user = User.withUsername(customer.getEmail()).password(customer.getPassword()).roles("CUSTOMER").build();
        return new AuthResponse(jwtService.generateToken(user), customer.getFullName(), customer.getEmail());
    }

    public AuthResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase();
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        Customer customer = customers.findByEmail(email)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        var user = User.withUsername(customer.getEmail()).password(customer.getPassword()).roles("CUSTOMER").build();
        return new AuthResponse(jwtService.generateToken(user), customer.getFullName(), customer.getEmail());
    }
}
