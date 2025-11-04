package com.example.vulnapp.configuration;

import com.example.vulnapp.model.User;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final com.example.vulnapp.services.UserService userService;

    public DataLoader(com.example.vulnapp.services.UserService userService) {
        this.userService = userService;
    }

    @Override
    public void run(String... args) throws Exception {
        // Crea un usuario de prueba (contraseña en claro)
        if (userService.findByUsername("admin").isEmpty()) {
            User u = new User("admin", "admin123", "Administrator");
            userService.save(u);
            System.out.println("User 'admin' created with password 'admin123'");
        }
    }
}
