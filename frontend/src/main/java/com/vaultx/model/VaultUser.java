package com.vaultx.model;

import java.time.LocalDateTime;

/**
 * Model representing authenticated user and vault session.
 */
public class VaultUser {
    private final String id;
    private final String name;
    private final String email;
    private final String role;
    private final String avatarInitials;
    private final LocalDateTime lastLogin;

    public VaultUser(String id, String name, String email, String role, String avatarInitials) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.avatarInitials = avatarInitials;
        this.lastLogin = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getAvatarInitials() {
        return avatarInitials;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }
}
