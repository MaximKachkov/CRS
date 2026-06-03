package com.mycompany.crsproject.model;

import com.mycompany.crsproject.util.EmailValidatorUtil;
import com.mycompany.crsproject.util.ValidationUtil;

import java.io.Serializable;

public abstract class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String username;
    private String passwordHash;
    private String fullName;
    private String email;
    private boolean active;

    protected User() {
        // protected default constructor for inheritance + serialization
    }

    protected User(String id,
                   String username,
                   String passwordHash,
                   String fullName,
                   String email,
                   boolean active) {
        // setters are used so validations always apply
        setId(id);
        setUsername(username);
        setPasswordHash(passwordHash);
        setFullName(fullName);
        setEmail(email);
        this.active = active;
    }

    public abstract String getRoleDisplayName();

    public abstract String getRoleCode();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        // enforce a real ID since it is used as primary identifier in storage
        this.id = ValidationUtil.requireNonBlank(id, "User ID");
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        // normalize usernames to lowercase to avoid duplicates like Admin/admin
        this.username = ValidationUtil.requireNonBlank(username, "Username").toLowerCase();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        // hash must exist (raw password should never be stored)
        this.passwordHash = ValidationUtil.requireNonBlank(passwordHash, "Password hash");
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        // name must be present for UI display
        this.fullName = ValidationUtil.requireNonBlank(fullName, "Full name");
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        // allow blank email, but validate format if provided
        String e = (email == null) ? "" : email.trim();
        if (!e.isEmpty() && !EmailValidatorUtil.isValid(e)) {
            throw new IllegalArgumentException("Invalid email format: " + e);
        }
        this.email = e;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        // active flag controls login/usage access
        this.active = active;
    }

    @Override
    public String toString() {
        // readable output used by debug viewer and logs
        return fullName + " [" + getRoleDisplayName() + "] (" + username + ")";
    }
}
