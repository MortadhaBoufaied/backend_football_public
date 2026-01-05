package com.footballacademy.config.data;

import com.footballacademy.model.Role;
import com.footballacademy.model.User;
import com.footballacademy.model.Division;
import com.footballacademy.repository.RoleRepository;
import com.footballacademy.repository.UserRepository;
import com.footballacademy.repository.DivisionRepository;
import com.footballacademy.services.roles.RoleService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleService roleService;
    private final DivisionRepository divisionRepository;

    public DataInitializer(
            RoleRepository roleRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            RoleService roleService,
            DivisionRepository divisionRepository
    ) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.roleService = roleService;
        this.divisionRepository = divisionRepository;
    }

    @Override
    public void run(String... args) {
        initializeRoles();
        initializeAdminUser();
        initializeDivisions();
        //resetAllUserPasswords();
        System.out.println("✅ Data initialization completed!");
    }

    private void initializeRoles() {
        String[] roleNames = {"PLAYER", "PARENT", "TRAINER", "ADMIN"};
        for (String roleName : roleNames) {
            if (roleRepository.findByName(roleName).isEmpty()) {
                Role role = new Role(roleName);
                roleRepository.save(role);
                System.out.println("✅ Created role: " + roleName);
            } else {
                System.out.println("✅ Role already exists: " + roleName);
            }
        }
    }

    private void initializeAdminUser() {
        String adminEmail = "boufaiedmortadha7@gmail.com";
        Optional<User> existing = userRepository.findByEmail(adminEmail);
        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new RuntimeException("ADMIN role not found"));

        if (existing.isEmpty()) {
            User adminUser = new User();
            adminUser.setNom("System Administrator");
            adminUser.setEmail(adminEmail);
            adminUser.setMdp(passwordEncoder.encode("admin123"));
            adminUser.setMainRole(User.UserRole.ADMIN);

            User savedUser = userRepository.save(adminUser);
            savedUser.getRoles().add(adminRole);
            savedUser = userRepository.save(savedUser);
            roleService.createRoleSpecificEntity(savedUser);
            System.out.println("✅ Created admin user: " + adminEmail);
        } else {
            User adminUser = existing.get();
            boolean hasAdminRole = adminUser.getRoles().stream()
                    .anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getName()));

            if (!hasAdminRole) {
                adminUser.getRoles().add(adminRole);
                adminUser = userRepository.save(adminUser);
                System.out.println("✅ Admin user role repaired: ADMIN mapped in user_roles");
            } else {
                System.out.println("✅ Admin user already has ADMIN role");
            }

            try {
                roleService.createRoleSpecificEntity(adminUser);
            } catch (Exception e) {
                System.out.println("ℹ️ Admin entity already present (or created): " + e.getMessage());
            }
        }
    }

    private void initializeDivisions() {
        record Div(String nom, String cat) {}

        Div[] divs = new Div[]{
                new Div("École de Foot A", "École de Foot (5-8 ans)"),
                new Div("École de Foot B", "École de Foot (5-8 ans)"),
                new Div("Pré‑Poussins A", "Pré‑Poussins (U9)"),
                new Div("Poussins A", "Poussins (U10)"),
                new Div("Poussins B", "Poussins (U10)"),
                new Div("Benjamins A", "Benjamins (U12)"),
                new Div("Benjamins B", "Benjamins (U12)"),
                new Div("Minimes A", "Minimes (U14)"),
                new Div("Minimes B", "Minimes (U14)"),
                new Div("Cadets A", "Cadets (U16)"),
                new Div("Cadets B", "Cadets (U16)"),
                new Div("Juniors A", "Juniors (U18)"),
                new Div("Juniors B", "Juniors (U18)"),
                new Div("Espoirs", "Espoirs / U21"),
                new Div("Séniors A", "Séniors (21+ ans)"),
                new Div("Séniors B", "Séniors (21+ ans)"),
                new Div("Vétérans", "Vétérans (35+ ans)"),
                new Div("Féminines U14", "Féminines"),
                new Div("Féminines U18", "Féminines"),
                new Div("Loisirs", "Loisirs")
        };

        for (Div d : divs) {
            boolean exists = divisionRepository
                    .findByNomIgnoreCaseAndCategorieIgnoreCase(d.nom(), d.cat())
                    .isPresent();

            if (!exists) {
                Division newDiv = new Division(d.nom(), d.cat());
                divisionRepository.save(newDiv);
                System.out.println("✅ Created division: " + d.nom() + " — " + d.cat());
            } else {
                System.out.println("ℹ️ Division already exists: " + d.nom() + " — " + d.cat());
            }
        }

        System.out.println("✅ Divisions initialization done.");
    }

    /**
     * Reset passwords of all users to "admin123"

    private void resetAllUserPasswords() {
        String defaultPassword = "admin123";
        Iterable<User> allUsers = userRepository.findAll();

        for (User user : allUsers) {
            user.setMdp(passwordEncoder.encode(defaultPassword));
            userRepository.save(user);
            System.out.println("🔑 Password reset for user: " + user.getEmail());
        }

        System.out.println("✅ All user passwords reset to 'admin123'");
    }  */
}






