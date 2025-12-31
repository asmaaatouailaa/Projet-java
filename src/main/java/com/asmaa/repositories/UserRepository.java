package com.asmaa.repositories;

import com.asmaa.entities.User;
import com.asmaa.entities.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    // Tous les utilisateurs par rôle
    List<User> findByRole(UserRole role);

    // Tous les utilisateurs actifs par rôle
    List<User> findByRoleAndActifTrue(UserRole role);

    // Recherche par nom ou prénom (insensible à la casse)
    List<User> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(String nom, String prenom);

    // Compter les utilisateurs par rôle
    Long countByRole(UserRole role);
}