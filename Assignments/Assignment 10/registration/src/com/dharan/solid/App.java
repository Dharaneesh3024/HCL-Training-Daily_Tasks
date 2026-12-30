package com.dharan.solid;

import com.dharan.solid.notification.MailClientAdapter;
import com.dharan.solid.notification.ThirdPartyMailClient;
import com.dharan.solid.repository.InMemoryUserRepository;
import com.dharan.solid.security.PasswordHasherFactory;
import com.dharan.solid.service.UserRegistrationService;
import com.dharan.solid.validation.UserValidator;

public class App {

    public static void main(String[] args) {
        for (String algorithm : new String[] {"sha256", "pbkdf2"}) {
            UserRegistrationService service = new UserRegistrationService(
                    new UserValidator(),
                    new InMemoryUserRepository(),
                    PasswordHasherFactory.create(algorithm),
                    new MailClientAdapter(new ThirdPartyMailClient()));
            System.out.println(algorithm + " -> " + service.register("dharan", "dharan@example.com", "Secret@123")
                    .getPasswordHash());
        }

        UserRegistrationService service = new UserRegistrationService(new UserValidator(),
                new InMemoryUserRepository(), PasswordHasherFactory.create("sha256"),
                new MailClientAdapter(new ThirdPartyMailClient()));
        try {
            service.register("ab", "not-an-email", "short");
        } catch (IllegalArgumentException e) {
            System.out.println("rejected -> " + e.getMessage());
        }
        service.register("asha", "asha@example.com", "Asha@12345");
        try {
            service.register("asha", "asha2@example.com", "Asha@12345");
        } catch (IllegalStateException e) {
            System.out.println("rejected -> " + e.getMessage());
        }
    }
}
