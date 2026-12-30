package com.dharan.solid.security;

public interface PasswordHasher {

    String hash(String password);
}
