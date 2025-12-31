package com.asmaa.services;

import com.asmaa.entities.User;
import com.asmaa.entities.enums.UserRole;
import com.asmaa.repositories.EventRepository;
import com.asmaa.repositories.ReservationRepository;
import com.asmaa.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final ReservationRepository reservationRepository;
    private final PasswordEncoder passwordEncoder;

    // Inscription avec validation simple + hashage du mot de passe
    public User registerUser(String nom, String prenom, String email,
                             String password, UserRole role) {
        return registerUser(nom, prenom, email, password, role, null);
    }

    public User registerUser(String nom, String prenom, String email,
                             String password, UserRole role, String telephone) {
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email déjà utilisé");
        }

        User user = new User();
        user.setNom(nom);
        user.setPrenom(prenom);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setTelephone(telephone);

        return userRepository.save(user);
    }

    // Authentification (email / mot de passe)
    public User authenticate(String email, String rawPassword) {
        User user = findByEmail(email);
        if (!user.getActif()) {
            throw new RuntimeException("Compte désactivé");
        }
        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new RuntimeException("Email ou mot de passe invalide");
        }
        return user;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
    }

    // Mise à jour du profil utilisateur
    public User updateProfile(Long userId, String nom, String prenom, String telephone) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        user.setNom(nom);
        user.setPrenom(prenom);
        user.setTelephone(telephone);
        return userRepository.save(user);
    }

    // Changement de mot de passe
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("Ancien mot de passe incorrect");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    // Activation / désactivation d'un compte
    public void setActive(Long userId, boolean actif) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        user.setActif(actif);
        userRepository.save(user);
    }

    // Liste des utilisateurs avec filtre par rôle et actif
    public List<User> listUsers(UserRole role, Boolean actif) {
        if (role != null && Boolean.TRUE.equals(actif)) {
            return userRepository.findByRoleAndActifTrue(role);
        } else if (role != null) {
            return userRepository.findByRole(role);
        } else {
            return userRepository.findAll();
        }
    }

    // Statistiques utilisateur de base
    public long countEventsCreated(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return eventRepository.findByOrganisateurAndStatut(user, null).size();
    }

    public double totalAmountSpent(User user) {
        return reservationRepository.sumMontantTotalByUtilisateur(user);
    }

    // Méthodes pour les vues
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void updateUser(Long userId, String nom, String prenom, String telephone) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        user.setNom(nom);
        user.setPrenom(prenom);
        user.setTelephone(telephone);
        userRepository.save(user);
    }

    public void deactivateUser(Long userId) {
        setActive(userId, false);
    }

    public void activateUser(Long userId) {
        setActive(userId, true);
    }

    public java.util.Map<String, Object> getUserStatistics(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        long totalReservations = reservationRepository.findByUtilisateur(user).size();
        long totalEventsCreated = eventRepository.findByOrganisateurAndStatut(user, null).size();
        double totalSpent = totalAmountSpent(user);

        // Compter les événements à venir
        long upcomingEvents = reservationRepository.findByUtilisateur(user).stream()
                .filter(r -> r.getEvenement() != null &&
                        r.getEvenement().getDateDebut() != null &&
                        r.getEvenement().getDateDebut().isAfter(java.time.LocalDateTime.now()) &&
                        (r.getStatut().name().equals("CONFIRMEE") || r.getStatut().name().equals("EN_ATTENTE")))
                .count();

        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("totalReservations", totalReservations);
        stats.put("totalEventsCreated", totalEventsCreated);
        stats.put("totalSpent", totalSpent);
        stats.put("upcomingEvents", upcomingEvents);
        return stats;
    }
}