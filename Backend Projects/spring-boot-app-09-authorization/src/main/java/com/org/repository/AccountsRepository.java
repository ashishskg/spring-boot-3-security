package com.org.repository;

import com.org.model.Accounts;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data repository for {@link com.org.model.Accounts}.
 */
@Repository
public interface AccountsRepository extends CrudRepository<Accounts, Long> {

    /**
     * Finds account details for a given customer.
     *
     * @param customerId customer id
     * @return account details
     */
    Accounts findByCustomerId(long customerId);

}
