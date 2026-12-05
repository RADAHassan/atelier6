package ma.fstt.atelier6.config;

import ma.fstt.atelier6.entities.Permission;
import ma.fstt.atelier6.entities.Role;
import ma.fstt.atelier6.entities.User;
import ma.fstt.atelier6.repositories.PermissionRepository;
import ma.fstt.atelier6.repositories.RoleRepository;
import ma.fstt.atelier6.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * Jeu de donnees initial (idempotent) : droits, profils et comptes de demonstration.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Autowired
    private PermissionRepository permissionRepository;
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        Map<String, String> perms = new LinkedHashMap<>();
        perms.put("USERS_READ", "Consulter les utilisateurs");
        perms.put("USERS_WRITE", "Creer / modifier les utilisateurs");
        perms.put("USERS_DELETE", "Supprimer les utilisateurs");
        perms.put("ROLES_READ", "Consulter les profils");
        perms.put("ROLES_WRITE", "Creer / modifier / supprimer les profils");
        perms.put("PERMISSIONS_READ", "Consulter les droits");
        perms.put("PERMISSIONS_WRITE", "Creer / modifier / supprimer les droits");
        perms.put("PROFILE_READ", "Consulter son propre profil");

        Map<String, Permission> p = new HashMap<>();
        perms.forEach((name, desc) -> p.put(name, permissionRepository.findByName(name)
                .orElseGet(() -> permissionRepository.save(Permission.builder().name(name).description(desc).build()))));

        Role admin = role("ADMIN", "Administrateur : tous les droits", new HashSet<>(p.values()));
        Role manager = role("MANAGER", "Gestionnaire des utilisateurs",
                Set.of(p.get("USERS_READ"), p.get("USERS_WRITE"), p.get("ROLES_READ"),
                        p.get("PERMISSIONS_READ"), p.get("PROFILE_READ")));
        Role user = role("USER", "Utilisateur standard", Set.of(p.get("PROFILE_READ")));

        user("admin", "admin@atelier6.ma", "admin123", "Super", "Admin", admin);
        user("manager", "manager@atelier6.ma", "manager123", "Mehdi", "Manager", manager);
        user("user", "user@atelier6.ma", "user123", "Sara", "User", user);
    }

    private Role role(String name, String description, Set<Permission> permissions) {
        return roleRepository.findByName(name).orElseGet(() -> roleRepository.save(Role.builder()
                .name(name).description(description).permissions(new HashSet<>(permissions)).build()));
    }

    private void user(String username, String email, String password, String first, String last, Role role) {
        if (!userRepository.existsByUsername(username)) {
            userRepository.save(User.builder()
                    .username(username).email(email)
                    .password(passwordEncoder.encode(password))
                    .firstName(first).lastName(last)
                    .enabled(true)
                    .roles(new HashSet<>(Set.of(role)))
                    .build());
            log.info("Compte de demonstration cree : {} / {}", username, password);
        }
    }
}
