package com.nextgen.voting.config;

import com.nextgen.voting.entity.Admin;
import com.nextgen.voting.repository.AdminRepository;
import com.nextgen.voting.service.ElectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** On startup: make sure the election row and the admin account exist. */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    static final String DEFAULT_ADMIN_PASSWORD = "ChangeMe@123";

    private final AdminRepository adminRepository;
    private final ElectionService electionService;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;

    public DataSeeder(AdminRepository adminRepository, ElectionService electionService, PasswordEncoder passwordEncoder,
                      @Value("${app.admin.username}") String adminUsername,
                      @Value("${app.admin.password}") String adminPassword) {
        this.adminRepository = adminRepository;
        this.electionService = electionService;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        electionService.current();
        if (!adminRepository.existsByUsername(adminUsername)) {
            adminRepository.save(new Admin(adminUsername, passwordEncoder.encode(adminPassword)));
            log.info("Created admin account '{}'", adminUsername);
        }
        if (DEFAULT_ADMIN_PASSWORD.equals(adminPassword)) {
            log.warn("Admin is using the default password. Set ADMIN_PASSWORD before using this for a real election.");
        }
    }
}
