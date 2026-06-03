package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.AuditAction;
import com.mycompany.crsproject.model.User;
import com.mycompany.crsproject.repository.UserRepository;
import com.mycompany.crsproject.util.ValidationUtil;
import com.mycompany.crsproject.util.PasswordUtil;

import java.util.List;

public class UserService {

    private final UserRepository userRepository;
    private final EmailNotificationService emailNotificationService;
    private final AuthorizationService authorizationService;
    private final AuditLogService auditLogService;

    public UserService() {
        // default wiring for normal app usage
        this.userRepository = new UserRepository();
        this.emailNotificationService = new EmailNotificationService();
        this.authorizationService = new AuthorizationService();
        this.auditLogService = new AuditLogService();
    }

    public List<User> getAllUsers() {
        // only System Admin can manage/view users
        authorizationService.requireUserManagement(SessionContext.getCurrentUser());
        return userRepository.findAll();
    }

    public User findById(String id) {
        // only System Admin can manage/view users
        authorizationService.requireUserManagement(SessionContext.getCurrentUser());
        String uid = (id == null) ? "" : id.trim();
        if (uid.isEmpty()) return null;
        return userRepository.findById(uid);
    }

    public User findByUsername(String username) {
        // only System Admin can manage/view users
        authorizationService.requireUserManagement(SessionContext.getCurrentUser());
        String u = (username == null) ? "" : username.trim();
        if (u.isEmpty()) return null;
        return userRepository.findByUsername(u);
    }

    public void createUser(User newUser, String plainPassword) {
        // only System Admin can create accounts
        authorizationService.requireUserManagement(SessionContext.getCurrentUser());

        if (newUser == null) throw new ServiceException("User cannot be null");

        // validate base fields first
        newUser.setId(ValidationUtil.requireNonBlank(newUser.getId(), "User ID"));
        newUser.setUsername(ValidationUtil.requireNonBlank(newUser.getUsername(), "Username")); // setter normalizes to lowercase
        newUser.setFullName(ValidationUtil.requireNonBlank(newUser.getFullName(), "Full name"));
        newUser.setEmail(ValidationUtil.requireValidEmailOrBlank(newUser.getEmail(), "email"));

        // password rule is basic but still enforced
        String pw = ValidationUtil.requireNonBlank(plainPassword, "Password");
        if (pw.length() < 4) throw new ServiceException("Password must be at least 4 characters");

        // prevent duplicate usernames
        if (userRepository.findByUsername(newUser.getUsername()) != null) {
            throw new ServiceException("Username already exists");
        }

        // store only hashed passwords
        newUser.setPasswordHash(PasswordUtil.hashPassword(pw));
        newUser.setActive(true);

        userRepository.add(newUser);

        // audit user creation event
        auditLogService.log(
                SessionContext.getCurrentUser(),
                AuditAction.USER_CREATE,
                newUser.getId(),
                "Created user username=" + safe(newUser.getUsername()) + " role=" + safe(newUser.getRoleCode())
        );

        // optional email notification (only if email exists)
        notifyIfPossible(
                newUser.getEmail(),
                "CRS Account Created",
                "Hello " + safe(newUser.getFullName()) + ",\nYour CRS account has been created.\nUsername: " + newUser.getUsername()
        );
    }

    public boolean updateUser(User updated) {
        // only System Admin can update accounts
        authorizationService.requireUserManagement(SessionContext.getCurrentUser());

        if (updated == null) throw new ServiceException("User cannot be null");

        // id identifies which record to update
        String id = ValidationUtil.requireNonBlank(updated.getId(), "User ID");

        User existing = userRepository.findById(id);
        if (existing == null) {
            throw new ServiceException("User not found: " + id);
        }

        // only update fields that were provided
        if (updated.getUsername() != null) {
            String u = ValidationUtil.requireNonBlank(updated.getUsername(), "Username");
            existing.setUsername(u); // setter normalizes to lowercase
        }

        if (updated.getFullName() != null) {
            existing.setFullName(ValidationUtil.requireNonBlank(updated.getFullName(), "Full name"));
        }

        if (updated.getEmail() != null) {
            existing.setEmail(ValidationUtil.requireValidEmailOrBlank(updated.getEmail(), "email"));
        }

        boolean ok = userRepository.update(existing);

        // log update only if persistence succeeded
        if (ok) {
            auditLogService.log(
                    SessionContext.getCurrentUser(),
                    AuditAction.USER_UPDATE,
                    existing.getId(),
                    "Updated user username=" + safe(existing.getUsername())
                            + " active=" + existing.isActive()
                            + " role=" + safe(existing.getRoleCode())
            );
        }

        return ok;
    }

    public boolean deactivateUser(String userId) {
        // only System Admin can deactivate users
        authorizationService.requireUserManagement(SessionContext.getCurrentUser());

        String uid = ValidationUtil.requireNonBlank(userId, "User ID");

        User u = userRepository.findById(uid);
        if (u == null) return false;

        // soft-disable account (keeps record but prevents login)
        u.setActive(false);
        boolean ok = userRepository.update(u);

        if (ok) {
            auditLogService.log(
                    SessionContext.getCurrentUser(),
                    AuditAction.USER_DEACTIVATE,
                    uid,
                    "Deactivated user username=" + safe(u.getUsername())
            );

            // optional email notification (only if email exists)
            notifyIfPossible(
                    u.getEmail(),
                    "CRS Account Deactivated",
                    "Hello " + safe(u.getFullName()) + ",\nYour CRS account has been deactivated."
            );
        }
        return ok;
    }

    public boolean resetPassword(String userId, String newPlainPassword) {
        // only System Admin can reset passwords
        authorizationService.requireUserManagement(SessionContext.getCurrentUser());

        String uid = ValidationUtil.requireNonBlank(userId, "User ID");
        String pw = ValidationUtil.requireNonBlank(newPlainPassword, "New password");
        if (pw.length() < 4) throw new ServiceException("New password must be at least 4 characters");

        User u = userRepository.findById(uid);
        if (u == null) return false;

        // store only hashed password
        u.setPasswordHash(PasswordUtil.hashPassword(pw));
        boolean ok = userRepository.update(u);

        if (ok) {
            auditLogService.log(
                    SessionContext.getCurrentUser(),
                    AuditAction.USER_PASSWORD_RESET,
                    uid,
                    "Password reset for username=" + safe(u.getUsername())
            );

            // optional email notification (only if email exists)
            notifyIfPossible(
                    u.getEmail(),
                    "CRS Password Reset",
                    "Hello " + safe(u.getFullName()) + ",\nYour password has been reset."
            );
        }
        return ok;
    }

    private void notifyIfPossible(String email, String subject, String body) {
        // skip sending if email is missing/blank
        String e = (email == null) ? "" : email.trim();
        if (e.isEmpty()) return;
        emailNotificationService.sendAndLog(e, subject, body);
    }

    private String safe(String v) {
        // helper to avoid NPE in string building
        return v == null ? "" : v;
    }
}
