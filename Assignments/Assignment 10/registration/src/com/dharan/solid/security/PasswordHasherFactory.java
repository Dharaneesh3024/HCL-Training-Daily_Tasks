package com.dharan.solid.security;

public final class PasswordHasherFactory {

    private PasswordHasherFactory() {
    }

    public static PasswordHasher create(String name) {
        return switch (name.toLowerCase()) {
            case "sha256" -> new Sha256PasswordHasher();
            case "pbkdf2" -> new Pbkdf2PasswordHasher();
            default -> throw new IllegalArgumentException("Unknown hasher " + name);
        };
    }
}
