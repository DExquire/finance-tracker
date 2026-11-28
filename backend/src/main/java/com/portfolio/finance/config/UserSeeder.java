package com.portfolio.finance.config;

import com.portfolio.finance.model.AppUser;
import com.portfolio.finance.model.Role;
import com.portfolio.finance.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Seeds default accounts (both profiles). Passwords are BCrypt-encoded at startup.
 *  Demo credentials:  admin / admin123 (ADMIN),  user / user123 (USER).
 *  Under the "postgres" profile the rows are already created by Flyway (V3__seed_users.sql),
 *  so the count guard below makes this a no-op there. */
@Configuration
public class UserSeeder {

    @Bean
    CommandLineRunner seedUsers(UserRepository users, PasswordEncoder encoder) {
        return args -> {
            if (users.count() > 0) return;
            users.save(new AppUser("admin", encoder.encode("admin123"), Role.ADMIN));
            users.save(new AppUser("user", encoder.encode("user123"), Role.USER));
        };
    }
}
