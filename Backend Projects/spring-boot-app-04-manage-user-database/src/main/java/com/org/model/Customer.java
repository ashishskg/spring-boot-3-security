package com.org.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * JPA entity representing an application customer/user.
 *
 * <p>This entity is used for authentication/authorization (email, encoded password, and role).
 *
 * <p>Key annotations used:
 *
 * <p><b>{@code @Entity}</b>: Marks this class as a JPA-managed entity.
 *
 * <p><b>{@code @Table}</b>: Maps the entity to a specific database table.
 *
 * <p><b>{@code @Id}</b> and <b>{@code @GeneratedValue}</b>: Define the primary key and how it is generated.
 *
 * <p><b>{@code @Getter}/{@code @Setter}</b> (Lombok): Generate accessor methods at compile time.
 */
@Entity
@Table(name = "customer")
@Getter
@Setter
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    private String email;
    private String pwd;
    private String role;
}
