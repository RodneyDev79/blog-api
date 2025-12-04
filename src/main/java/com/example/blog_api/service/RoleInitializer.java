package com.example.blog_api.service;

import com.example.blog_api.model.Role;
import com.example.blog_api.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component // Marks this as a component managed by Spring
public class RoleInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public RoleInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    // This method runs once immediately after the application context is loaded
    @Override
    public void run(String... args) throws Exception {
        
        // Check if the 'roles' table is empty
        if (roleRepository.count() == 0) {
            System.out.println("No roles found. Initializing ROLE_USER and ROLE_ADMIN.");
            
            Role userRole = new Role("ROLE_USER");
            Role adminRole = new Role("ROLE_ADMIN");

            // Save the roles to the database
            roleRepository.saveAll(List.of(userRole, adminRole));
        } else {
            System.out.println("Roles already exist. Skipping initialization.");
        }
    }
}
