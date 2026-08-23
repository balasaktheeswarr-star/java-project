package com.spicas.service;

import com.spicas.model.User;
import com.spicas.repository.UserRepository;
import com.spicas.security.PasswordHasher;
import com.spicas.security.Role;
import com.spicas.security.Session;
import com.spicas.security.SessionManager;
import com.spicas.util.AppException;
import java.util.List;

public class AuthService {
    private UserRepository userRepository = new UserRepository();

    public Session login(String username, String password, String ip) {
        User user = userRepository.findByUsername(username);
        if (user == null || !user.isActive()) {
            throw new AppException(401, "Invalid username or account is disabled");
        }
        if (!PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
            throw new AppException(401, "Invalid password");
        }
        userRepository.updateLastLogin(user.getId());
        return SessionManager.getInstance().createSession(user.getId(), user.getUsername(), user.getRole(), user.getFullName(), ip);
    }

    public void logout(String token) {
        SessionManager.getInstance().invalidateSession(token);
    }

    public void changePassword(int userId, String oldPass, String newPass) {
        User user = userRepository.findById(userId);
        if (user == null || !PasswordHasher.verifyPassword(oldPass, user.getPasswordHash())) {
            throw new AppException(401, "Invalid old password");
        }
        user.setPasswordHash(PasswordHasher.hashPassword(newPass));
        userRepository.update(user);
    }

    public User register(String username, String email, String password, Role role, String fullName) {
        if (userRepository.findByUsername(username) != null) {
            throw new AppException(400, "Username already exists");
        }
        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setPasswordHash(PasswordHasher.hashPassword(password));
        u.setRole(role);
        u.setFullName(fullName);
        u.setActive(true);
        int id = userRepository.save(u);
        u.setId(id);
        return u;
    }

    public User findUser(int id) {
        return userRepository.findById(id);
    }

    public List<User> listUsers() {
        return userRepository.findAll();
    }

    public void updateUser(User u) {
        userRepository.update(u);
    }

    public void toggleUserStatus(int id) {
        User u = userRepository.findById(id);
        if (u != null) {
            u.setActive(!u.isActive());
            userRepository.update(u);
        }
    }

    public void seedDefaultUsers() {
        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            register("admin", "admin@spicas.com", "Admin@2024", Role.ADMIN, "System Administrator");
            register("advisor1", "advisor1@spicas.com", "Advisor@2024", Role.ADVISOR, "Academic Advisor");
            register("staff1", "staff1@spicas.com", "Staff@2024", Role.STAFF, "Support Staff");
            register("stu001", "stu001@spicas.com", "Student@2024", Role.STUDENT, "Sample Student");
            System.out.println("Default users seeded.");
        }
    }
}
