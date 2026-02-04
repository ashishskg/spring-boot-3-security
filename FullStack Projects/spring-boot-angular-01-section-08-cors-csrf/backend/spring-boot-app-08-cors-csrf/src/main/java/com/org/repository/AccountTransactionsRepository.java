package com.org.repository;

import com.org.model.AccountTransactions;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data repository for {@link com.org.model.AccountTransactions}.
 */
@Repository
public interface AccountTransactionsRepository extends CrudRepository<AccountTransactions, String> {

    /**
     * Finds all transactions for a customer, ordered by transaction date descending.
     *
     * @param customerId customer id
     * @return list of transactions
     */
    List<AccountTransactions> findByCustomerIdOrderByTransactionDtDesc(long customerId);

}
