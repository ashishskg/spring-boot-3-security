package com.org.repository;

import com.org.model.Contact;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data repository for {@link com.org.model.Contact}.
 */
@Repository
public interface ContactRepository extends CrudRepository<Contact, String> {


}
