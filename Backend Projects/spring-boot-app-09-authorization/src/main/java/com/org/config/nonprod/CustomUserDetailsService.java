package com.org.config.nonprod;

import com.org.model.Customer;
import com.org.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * Custom {@link org.springframework.security.core.userdetails.UserDetailsService} implementation.
 *
 * <p>Spring Security uses this service during authentication to load a user from the database and
 * adapt it into {@link org.springframework.security.core.userdetails.UserDetails}.
 *
 * <p>In this module, authorities are loaded from the {@link com.org.model.Customer} relationship
 * and converted into {@link org.springframework.security.core.GrantedAuthority} instances.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;

    /**
     * Loads a user by email.
     *
     * @param username email
     * @return user details used by Spring Security
     * @throws UsernameNotFoundException if not found
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User details not found for the user." + username));
        List<GrantedAuthority> authorities = customer.getAuthorities().stream().map(authority -> new SimpleGrantedAuthority(authority.getName())).collect(Collectors.toList());
        return new User(customer.getEmail(), customer.getPwd(), authorities);
    }
}
