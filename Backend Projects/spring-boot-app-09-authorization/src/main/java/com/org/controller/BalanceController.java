package com.org.controller;

import com.org.model.AccountTransactions;
import com.org.repository.AccountTransactionsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller that exposes balance-related endpoints.
 *
 * <p>In this module, balance details are represented as a list of
 * {@link com.org.model.AccountTransactions} records.
 */
@RestController
@RequiredArgsConstructor
public class BalanceController {

    private final AccountTransactionsRepository accountTransactionsRepository;

    /**
     * Returns a list of transactions (balance-related) for the given customer, ordered by
     * transaction date descending.
     *
     * @param id customer id
     * @return list of account transactions if found, otherwise {@code null}
     */
    @GetMapping("/myBalance")
    public List<AccountTransactions> getBalanceDetails(@RequestParam long id) {
        List<AccountTransactions> accountTransactions = accountTransactionsRepository.findByCustomerIdOrderByTransactionDtDesc(id);
        if (accountTransactions != null) {
            return accountTransactions;
        }
        return null;
    }
}
