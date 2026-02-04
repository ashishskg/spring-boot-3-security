package com.org.repository;

import com.org.model.Cards;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data repository for {@link com.org.model.Cards}.
 */
@Repository
public interface CardsRepository extends CrudRepository<Cards, Long> {

    /**
     * Finds cards belonging to a customer.
     *
     * @param customerId customer id
     * @return list of cards
     */
    List<Cards> findByCustomerId(long customerId);

}
