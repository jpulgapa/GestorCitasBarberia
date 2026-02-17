package com.juan.barberia.config;

import com.juan.barberia.domain.user.Role;
import com.juan.barberia.domain.user.User;
import com.juan.barberia.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
public class DevSeedData implements CommandLineRunner {

    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    public DevSeedData(UserRepository userRepo, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        seedAdmin("Admin", "admin@barberia.com", "admin123");
        seedAdmin("Sebas", "sebas465yt@gmail.com", "123456");
    }

    private void seedAdmin(String name, String email, String rawPassword) {
        String normalized = email.toLowerCase().trim();
        User admin = userRepo.findByEmail(normalized).orElseGet(User::new);
        admin.setName(name);
        admin.setEmail(normalized);
        admin.setPasswordHash(encoder.encode(rawPassword));
        admin.setRole(Role.ADMIN);

        userRepo.save(admin);
    }
}
