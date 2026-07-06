package com.goarental.security;

import com.goarental.FileHandler;
import com.goarental.User;
import com.goarental.Admin;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

@Service
public class FileBasedUserDetailsService implements UserDetailsService {

    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    public FileBasedUserDetailsService(@org.springframework.context.annotation.Lazy org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Special case for admin login as per existing logic
        if (username.equalsIgnoreCase("admin")) {
            // we will need to load a hashed password for admin. 
            // The default Spring Security BCrypt hash for "admin123" is:
            // $2a$10$3Yd5Iq7h1Q21zP3Z9VjLpeE56J2kS7U2s2v9.w1yqZ208C9H.tFxa 
            // You can replace this with a proper DB load later if you want to store admin credentials in file too.
            return org.springframework.security.core.userdetails.User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123")) 
                    .roles("ADMIN")
                    .build();
        }

        // Check the customer database file
        try (BufferedReader br = new BufferedReader(new FileReader("customerAccount.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                if (data.length >= 3 && data[0].equalsIgnoreCase(username)) {
                    // Assuming data[1] contains the BCrypt hashed password
                    return org.springframework.security.core.userdetails.User.builder()
                            .username(data[0])
                            .password(data[1])
                            .roles("CUSTOMER")
                            .build();
                }
            }
        } catch (IOException e) {
            System.err.println("Account database missing or error reading.");
        }

        throw new UsernameNotFoundException("User not found: " + username);
    }
}
