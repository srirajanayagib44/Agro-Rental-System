package com.agro.config;

import com.agro.model.Equipment;
import com.agro.model.User;
import com.agro.repository.EquipmentRepository;
import com.agro.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create admin user if not exists
        if (userRepository.findByEmail("admin@example.com").isEmpty()) {
            User admin = new User();
            admin.setName("Admin User");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
        }

        // Create sample owner user if not exists
        if (userRepository.findByEmail("owner@example.com").isEmpty()) {
            User owner = new User();
            owner.setName("John Farmer");
            owner.setEmail("owner@example.com");
            owner.setPassword(passwordEncoder.encode("owner123"));
            owner.setRole(User.Role.OWNER);
            userRepository.save(owner);
        }

        // Create sample farmer user if not exists
        if (userRepository.findByEmail("farmer@example.com").isEmpty()) {
            User farmer = new User();
            farmer.setName("Jane Farmer");
            farmer.setEmail("farmer@example.com");
            farmer.setPassword(passwordEncoder.encode("farmer123"));
            farmer.setRole(User.Role.FARMER);
            userRepository.save(farmer);
        }

        // Create sample equipment if not exists
        User owner = userRepository.findByEmail("owner@example.com").orElseThrow();
        if (equipmentRepository.findAll().isEmpty()) {
            Equipment tractor = new Equipment("John Deere Tractor", "Tractor", new BigDecimal("150.00"), owner, "https://example.com/images/tractor.jpg");
            equipmentRepository.save(tractor);

            Equipment harvester = new Equipment("Case IH Harvester", "Harvester", new BigDecimal("200.00"), owner, "https://example.com/images/harvester.jpg");
            equipmentRepository.save(harvester);

            Equipment plow = new Equipment("Heavy Duty Plow", "Plow", new BigDecimal("50.00"), owner, "https://example.com/images/plow.jpg");
            equipmentRepository.save(plow);

            Equipment seeder = new Equipment("Precision Seeder", "Seeder", new BigDecimal("75.00"), owner, "https://example.com/images/seeder.jpg");
            equipmentRepository.save(seeder);

            Equipment sprayer = new Equipment("Crop Sprayer", "Sprayer", new BigDecimal("100.00"), owner, "https://example.com/images/sprayer.jpg");
            equipmentRepository.save(sprayer);
        }
    }
}
