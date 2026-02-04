package com.org.model;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

/**
 * JPA entity representing a customer's bank account details.
 *
 * <p>This entity is returned directly by API endpoints in this module.
 */
@Entity
@Getter
@Setter
public class Accounts {

    @Column(name = "customer_id")
    private long customerId;

    @Id
    @Column(name = "account_number")
    private String accountNumber;

    @Column(name = "account_type")
    private String accountType;

    @Column(name = "branch_address")
    private String branchAddress;

    @Column(name = "create_dt")
    private String createDt;

}
