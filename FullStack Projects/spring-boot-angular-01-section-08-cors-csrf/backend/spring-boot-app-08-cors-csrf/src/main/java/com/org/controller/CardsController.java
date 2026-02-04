package com.org.controller;

import com.org.model.Cards;
import com.org.repository.CardsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller that exposes card-related endpoints.
 */
@RestController
@RequiredArgsConstructor
public class CardsController {

    private final CardsRepository cardsRepository;

    /**
     * Returns card details for the given customer.
     *
     * @param id customer id
     * @return list of cards if found, otherwise {@code null}
     */
    @GetMapping("/myCards")
    public List<Cards> getCardDetails(@RequestParam long id) {
        List<Cards> cards = cardsRepository.findByCustomerId(id);
        if (cards != null) {
            return cards;
        }
        return null;
    }
}
