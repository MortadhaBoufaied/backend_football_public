package com.footballacademy.controllers_rest.admin;

import com.footballacademy.DTO.UserWithRoleDTO;
import com.footballacademy.model.AcademyInfo;
import com.footballacademy.model.ChatbotData;
import com.footballacademy.model.User;
import com.footballacademy.services.admin.AdminService;
import com.footballacademy.services.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    private final AdminService adminService;
 private final AuthService authService;

    public AdminController(AdminService adminService, AuthService authService) {
        this.adminService = adminService;
 this.authService = authService;
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody User userDetails, HttpServletRequest request) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid user ID"));
            }
            if (userDetails == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "User data cannot be null"));
            }
            User updatedUser = adminService.updateUser(id, userDetails);


            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found for update: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update user: " + e.getMessage()));
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid user ID"));
            }
            adminService.deleteUser(id);
            return ResponseEntity.ok(Map.of("message", "User deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found for deletion: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete user: " + e.getMessage()));
        }
    }

    
 @PostMapping("/users")
 public ResponseEntity<?> createUser(@RequestBody User user) {
   try {
     if (user == null) return ResponseEntity.badRequest().body(Map.of("error","User data cannot be null"));
     if (user.getMainRole() == null) user.setMainRole(User.UserRole.PLAYER);
     User created = authService.register(user);
     return ResponseEntity.status(HttpStatus.CREATED).body(created);
   } catch (Exception e) {
     return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Failed to create user: " + e.getMessage()));
   }
 }
@GetMapping("/users")
    public ResponseEntity<?> getAllUsers(HttpServletRequest request) {
        try {
            List<User> users = adminService.getAllUsers();
            if (users == null || users.isEmpty()) {
                return ResponseEntity.ok(Collections.emptyList());
            }

            // Seed default if missing + absolute URL
            for (User u : users) {
            }

            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch users: " + e.getMessage()));
        }
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<?> getUserWithRole(@PathVariable Long id, HttpServletRequest request) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid user ID"));
            }
            UserWithRoleDTO result = adminService.getUserWithRoleEntity(id);

            User u = result.getUser();
            if (u != null) {
            }

            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch user with role: " + e.getMessage()));
        }
    }

    @GetMapping("/academy-info")
    public ResponseEntity<?> getAcademyInfo() {
        try {
            AcademyInfo info = adminService.getAcademyInfo();
            if (info == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Academy information not found"));
            }
            return ResponseEntity.ok(info);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Academy info not found: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch academy info: " + e.getMessage()));
        }
    }

    @PutMapping("/academy-info")
    public ResponseEntity<?> updateAcademyInfo(@RequestBody AcademyInfo academyInfo) {
        try {
            if (academyInfo == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Academy info data cannot be null"));
            }
            AcademyInfo updatedInfo = adminService.updateAcademyInfo(academyInfo);
            return ResponseEntity.ok(updatedInfo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to update academy info: " + e.getMessage()));
        }
    }

    @PostMapping("/chatbot-data")
    public ResponseEntity<?> uploadChatbotData(@RequestBody ChatbotData chatbotData) {
        try {
            if (chatbotData == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Chatbot data cannot be null"));
            }
            ChatbotData createdData = adminService.uploadChatbotData(chatbotData);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdData);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to upload chatbot data: " + e.getMessage()));
        }
    }

    @GetMapping("/chatbot-data")
    public ResponseEntity<?> getAllChatbotData() {
        try {
            List<ChatbotData> data = adminService.getAllChatbotData();
            if (data == null || data.isEmpty()) {
                return ResponseEntity.ok(Collections.emptyList());
            }
            return ResponseEntity.ok(data);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch chatbot data: " + e.getMessage()));
        }
    }

    @DeleteMapping("/chatbot-data/{id}")
    public ResponseEntity<?> deleteChatbotData(@PathVariable Long id) {
        try {
            if (id == null || id <= 0) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid chatbot data ID"));
            }
            adminService.deleteChatbotData(id);
            return ResponseEntity.ok(Map.of("message", "Chatbot data deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Chatbot data not found for deletion: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to delete chatbot data: " + e.getMessage()));
        }
    }
}






