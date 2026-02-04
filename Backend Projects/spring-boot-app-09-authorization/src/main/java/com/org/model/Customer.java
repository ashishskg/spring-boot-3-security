package com.org.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.sql.Date;
import java.util.Set;


/**
 * JPA entity representing an application customer/user.
 *
 * <p>This entity is used by Spring Security authentication and authorization.
 *
 * <p>Key annotations used:
 *
 * <p><b>{@code @Entity}</b>: Marks this class as a JPA entity.
 *
 * <p><b>{@code @OneToMany}</b>: Maps the relationship between a customer and their authorities.
 *
 * <p><b>{@code @JsonProperty(WRITE_ONLY)}</b>: Prevents the password field from being serialized in responses.
 *
 * <p><b>{@code @JsonIgnore}</b>: Excludes fields like creation date/authorities from JSON output.
 */
@Entity
@Getter
@Setter
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private long id;

    private String name;

    private String email;

    @Column(name = "mobile_number")
    private String mobileNumber;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String pwd;

    private String role;

    @Column(name = "create_dt")
    @JsonIgnore
    private Date createDt;

    @OneToMany(mappedBy = "customer", fetch = FetchType.EAGER)
    @JsonIgnore
    private Set<Authority> authorities;

}
