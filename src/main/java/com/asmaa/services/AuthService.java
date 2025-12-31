package com.asmaa.services;

import com.asmaa.entities.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor  // Lombok génère le constructeur automatiquement
public class AuthService {
    private final UserService userService;

    public boolean login(String email, String password) {
        try {
            User user = userService.authenticate(email, password);
            return user != null;
        } catch (Exception e) {
            return false;
        }
    }
}