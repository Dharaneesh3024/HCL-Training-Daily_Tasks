package com.dharan.securitylab.security;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserDirectory implements UserDetailsService {

    public record Account(String username, String passwordHash, String role) {
    }

    private final Map<String, Account> accounts = new LinkedHashMap<>();

    public UserDirectory(PasswordEncoder encoder) {
        add("admin", encoder.encode("Admin@123"), "ADMIN");
        add("student", encoder.encode("Student@123"), "STUDENT");
    }

    public List<Account> all() {
        return List.copyOf(accounts.values());
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Account account = accounts.get(username);
        if (account == null) {
            throw new UsernameNotFoundException("Unknown user");
        }
        return User.withUsername(account.username()).password(account.passwordHash()).roles(account.role()).build();
    }

    private void add(String username, String passwordHash, String role) {
        accounts.put(username, new Account(username, passwordHash, role));
    }
}
