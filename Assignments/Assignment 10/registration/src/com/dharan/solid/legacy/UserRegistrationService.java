package com.dharan.solid.legacy;

import java.io.PrintWriter;
import java.net.Socket;
import java.security.MessageDigest;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.HexFormat;

public class UserRegistrationService {

    public void register(String username, String email, String password) throws Exception {
        if (username == null || username.length() < 3) {
            throw new IllegalArgumentException("username too short");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("bad email");
        }
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("password too short");
        }

        String hash = HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(password.getBytes()));

        try (Connection db = DriverManager.getConnection("jdbc:mysql://localhost/app", "root", "root");
             PreparedStatement insert = db.prepareStatement(
                     "insert into users (username, email, password_hash) values (?, ?, ?)")) {
            insert.setString(1, username);
            insert.setString(2, email);
            insert.setString(3, hash);
            insert.executeUpdate();
        }

        try (Socket smtp = new Socket("smtp.example.com", 25);
             PrintWriter out = new PrintWriter(smtp.getOutputStream(), true)) {
            out.println("MAIL FROM:<noreply@example.com>");
            out.println("RCPT TO:<" + email + ">");
            out.println("Subject: Welcome " + username);
        }
    }
}
