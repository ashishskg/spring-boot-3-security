package com.org.repository;

import com.org.model.Loans;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data repository for {@link com.org.model.Loans}.
 */
@Repository
public interface LoanRepository extends CrudRepository<Loans, Long> {

    /**
     * Finds loans belonging to a customer, ordered by start date descending.
     *
     * @param customerId customer id
     * @return list of loans
     */
    List<Loans> findByCustomerIdOrderByStartDtDesc(long customerId);

}
