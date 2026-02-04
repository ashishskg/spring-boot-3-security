package com.org.controller;

import com.org.model.Customer;
import com.org.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes user-related endpoints.
 *
 * <p>This module includes a public registration endpoint that stores a new {@link com.org.model.Customer}
 * in the database after encoding the password.
 *
 * <p>Key annotations used:
 *
 * <p><b>{@code @RestController}</b>: Declares a REST controller.
 *
 * <p><b>{@code @PostMapping}</b>: Maps HTTP POST requests to a handler method.
 *
 * <p><b>{@code @RequestBody}</b>: Binds JSON request content to a Java object.
 *
 * <p><b>{@code @RequiredArgsConstructor}</b> (Lombok): Generates a constructor for dependency injection.
 */
@RestController
@RequiredArgsConstructor
public class UserController {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Registers a new customer.
     *
     * <p>The password is encoded using the configured {@link org.springframework.security.crypto.password.PasswordEncoder}
     * before persistence.
     *
     * @param customer incoming customer payload
     * @return a response describing success/failure
     */
    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody Customer customer) {
        try {
            String hostPwd = passwordEncoder.encode(customer.getPwd());
            customer.setPwd(hostPwd);
            Customer savedCustomer = customerRepository.save(customer);
            if (savedCustomer.getId() > 0) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body("User registered successfully with id: " + savedCustomer.getId());
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("User registration failed");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(" An Error occured while registering user: " + e.getMessage());
        }
    }
}
