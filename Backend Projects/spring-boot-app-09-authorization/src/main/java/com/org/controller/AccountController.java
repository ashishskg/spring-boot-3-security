package com.org.controller;

import com.org.model.Accounts;
import com.org.repository.AccountsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller that exposes account-related endpoints backed by the database.
 *
 * <p>This module returns persisted domain objects (e.g. {@link com.org.model.Accounts}) and is
 * secured via Spring Security rules configured in the module's security configuration.
 */
@RestController
@RequiredArgsConstructor
public class AccountController {

    private final AccountsRepository accountsRepository;

    /**
     * Returns account details for the given customer.
     *
     * @param id customer id
     * @return account details if found, otherwise {@code null}
     */
    @GetMapping("/myAccount")
    public Accounts getAccountDetails(@RequestParam long id) {
        Accounts accounts = accountsRepository.findByCustomerId(id);
        if (accounts != null) {
            return accounts;
        }
        return null;
    }


}
