package com.org.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * JPA entity representing an authority/permission assigned to a customer.
 *
 * <p>This entity is linked to {@link com.org.model.Customer} and is used by
 * {@link org.springframework.security.core.userdetails.UserDetailsService} to build granted authorities.
 */
@Entity
@Table(name = "authorities")
@Getter
@Setter
public class Authority {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;
}
