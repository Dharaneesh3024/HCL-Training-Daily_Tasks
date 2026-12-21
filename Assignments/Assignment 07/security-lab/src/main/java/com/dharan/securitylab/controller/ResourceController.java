package com.dharan.securitylab.controller;

import com.dharan.securitylab.security.UserDirectory;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ResourceController {

    public record Profile(String username, List<String> roles) {
    }

    public record Mark(String subject, int score) {
    }

    public record UserSummary(String username, String role) {
    }

    private final UserDirectory users;

    public ResourceController(UserDirectory users) {
        this.users = users;
    }

    @GetMapping("/public/info")
    public Map<String, String> info() {
        return Map.of("service", "security-lab", "status", "up");
    }

    @GetMapping("/profile")
    public Profile profile(Authentication authentication) {
        List<String> roles = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority().substring("ROLE_".length()))
                .toList();
        return new Profile(authentication.getName(), roles);
    }

    @GetMapping("/student/marks")
    public List<Mark> marks() {
        return List.of(new Mark("Data Structures", 88), new Mark("Database Systems", 91), new Mark("Operating Systems", 79));
    }

    @GetMapping("/admin/users")
    public List<UserSummary> users() {
        return users.all().stream().map(account -> new UserSummary(account.username(), account.role())).toList();
    }
}
