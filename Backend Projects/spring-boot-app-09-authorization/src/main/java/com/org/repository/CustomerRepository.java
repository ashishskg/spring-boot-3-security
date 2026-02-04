package com.org.repository;

import com.org.model.Customer;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data repository for {@link com.org.model.Customer}.
 *
 * <p>Extends {@link org.springframework.data.repository.CrudRepository} to provide basic CRUD
 * operations and Spring Data derived queries.
 */
@Repository
public interface CustomerRepository extends CrudRepository<Customer, Long> {

    /**
     * Finds a customer by email.
     *
     * @param email customer email
     * @return an {@link Optional} containing the customer if present
     */
    Optional<Customer> findByEmail(String email);

}
