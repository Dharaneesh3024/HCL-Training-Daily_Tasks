package com.dharan.authservice.dto;

import com.dharan.authservice.model.AppUser;
import com.dharan.authservice.model.Role;
import java.util.Set;
import java.util.TreeSet;

public record UserResponse(Integer id, String username, Set<Role> roles, Integer customerId, boolean enabled) {

    public static UserResponse of(AppUser user) {
        return new UserResponse(user.getId(), user.getUsername(), new TreeSet<>(user.getRoles()),
                user.getCustomerId(), user.isEnabled());
    }
}
