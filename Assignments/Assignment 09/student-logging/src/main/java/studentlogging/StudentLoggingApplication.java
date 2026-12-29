package studentlogging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class StudentLoggingApplication {

    private static final Logger log = LoggerFactory.getLogger(StudentLoggingApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(StudentLoggingApplication.class, args);
    }

    @Bean
    ApplicationRunner startupMessage(Environment env) {
        return args -> log.info("Application ready on port {}", env.getProperty("server.port", "8080"));
    }
}
