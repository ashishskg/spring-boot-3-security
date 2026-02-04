package com.org.config;

import com.org.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import  com.org.model.Customer;

import java.util.List;

/**
 * Custom {@link org.springframework.security.core.userdetails.UserDetailsService} implementation.
 *
 * <p>This service integrates Spring Security authentication with the application's user data stored
 * in the database. During login, Spring Security calls {@link #loadUserByUsername(String)} and
 * expects a {@link org.springframework.security.core.userdetails.UserDetails} describing username,
 * password (encoded), and granted authorities.
 *
 * <p>Key annotations used:
 *
 * <p><b>{@code @Service}</b>: Marks this class as a Spring service component so it can be discovered
 * and injected.
 *
 * <p><b>{@code @RequiredArgsConstructor}</b> (Lombok): Generates a constructor for all {@code final}
 * fields, enabling constructor-based dependency injection.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;

    /**
     * Loads a user from the database by email and adapts it into Spring Security's
     * {@link org.springframework.security.core.userdetails.UserDetails} model.
     *
     * @param username the login identifier (email)
     * @return Spring Security user details
     * @throws UsernameNotFoundException if the user is not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User details not found for the user." + username));
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority(customer.getRole()));
        return new User(customer.getEmail(), customer.getPwd(),authorities);
    }
}
