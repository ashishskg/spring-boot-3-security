package com.org.controller;

import com.org.model.Contact;
import com.org.repository.ContactRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Date;
import java.util.Random;

/**
 * REST controller that exposes contact/inquiry endpoints.
 *
 * <p>This controller persists {@link com.org.model.Contact} records to the database.
 */
@RestController
@RequiredArgsConstructor
public class ContactController {

    private final ContactRepository contactRepository;

    /**
     * Saves a new contact inquiry.
     *
     * <p>A synthetic service request id is generated and the creation date is set before saving.
     *
     * @param contact incoming contact inquiry
     * @return persisted contact record
     */
    @PostMapping("/contact")
    public Contact saveContactInquiryDetails(@RequestBody Contact contact) {
        contact.setContactId(getServiceReqNumber());
        contact.setCreateDt(new Date(System.currentTimeMillis()));
        return contactRepository.save(contact);
    }

    /**
     * Generates a pseudo-random service request number.
     *
     * @return service request number
     */
    public String getServiceReqNumber() {
        Random random = new Random();
        int ranNum = random.nextInt(999999999 - 9999) + 9999;
        return "SR" + ranNum;
    }
}
