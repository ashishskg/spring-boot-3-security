package com.org.repository;

import com.org.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Spring Data JPA repository for {@link com.org.model.Customer}.
 *
 * <p>By extending {@link org.springframework.data.jpa.repository.JpaRepository}, Spring Data
 * automatically provides CRUD operations and query execution.
 *
 * <p>The {@code @Repository} annotation marks this interface as a persistence component and enables
 * Spring's exception translation for data access operations.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Finds a customer by email.
     *
     * <p>Spring Data derives the query from the method name.
     *
     * @param email customer email
     * @return an {@link Optional} containing the customer if present
     */
    Optional<Customer> findByEmail(String email);
}
