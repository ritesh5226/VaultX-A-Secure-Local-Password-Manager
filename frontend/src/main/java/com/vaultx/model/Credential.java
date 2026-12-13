package com.vaultx.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Model representing a single stored credential entry.
 */
public class Credential {
    private String id;
    private String title;
    private String url;
    private String username;
    private String password;
    private CredentialCategory category;
    private String notes;
    private boolean favorite;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastUsedAt;

    public Credential() {
        this.id = UUID.randomUUID().toString();
        this.category = CredentialCategory.LOGINS;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.favorite = false;
        this.notes = "";
    }

    public Credential(String title, String url, String username, String password, CredentialCategory category) {
        this();
        this.title = title;
        this.url = url;
        this.username = username;
        this.password = password;
        this.category = category;
    }

    public Credential(String id, String title, String url, String username, String password, 
                      CredentialCategory category, String notes, boolean favorite,
                      LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.url = url;
        this.username = username;
        this.password = password;
        this.category = category;
        this.notes = notes != null ? notes : "";
        this.favorite = favorite;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.updatedAt = updatedAt != null ? updatedAt : LocalDateTime.now();
        this.lastUsedAt = updatedAt;
    }

    public Credential copy() {
        Credential copy = new Credential();
        copy.id = this.id;
        copy.title = this.title;
        copy.url = this.url;
        copy.username = this.username;
        copy.password = this.password;
        copy.category = this.category;
        copy.notes = this.notes;
        copy.favorite = this.favorite;
        copy.createdAt = this.createdAt;
        copy.updatedAt = this.updatedAt;
        copy.lastUsedAt = this.lastUsedAt;
        return copy;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.updatedAt = LocalDateTime.now();
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
        this.updatedAt = LocalDateTime.now();
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
        this.updatedAt = LocalDateTime.now();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
        this.updatedAt = LocalDateTime.now();
    }

    public CredentialCategory getCategory() {
        return category;
    }

    public void setCategory(CredentialCategory category) {
        this.category = category;
        this.updatedAt = LocalDateTime.now();
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isFavorite() {
        return favorite;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(LocalDateTime lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    /**
     * Extracts clean domain hostname or abbreviation for display.
     */
    public String getDomain() {
        if (url == null || url.trim().isEmpty()) {
            return title != null ? title.toLowerCase() : "";
        }
        String clean = url.trim().toLowerCase();
        if (clean.startsWith("https://")) clean = clean.substring(8);
        else if (clean.startsWith("http://")) clean = clean.substring(7);
        if (clean.startsWith("www.")) clean = clean.substring(4);
        int slash = clean.indexOf('/');
        if (slash != -1) clean = clean.substring(0, slash);
        return clean;
    }

    /**
     * Extracts a 2-character monogram for visual avatar badges.
     */
    public String getMonogram() {
        if (title == null || title.trim().isEmpty()) return "VX";
        String trimmed = title.trim();
        String[] words = trimmed.split("\\s+");
        if (words.length >= 2 && words[0].length() > 0 && words[1].length() > 0) {
            return ("" + words[0].charAt(0) + words[1].charAt(0)).toUpperCase();
        }
        if (trimmed.length() >= 2) {
            return trimmed.substring(0, 2).toUpperCase();
        }
        return trimmed.substring(0, 1).toUpperCase();
    }

    @Override
    public String toString() {
        return "Credential{" +
                "id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", username='" + username + '\'' +
                ", category=" + category +
                '}';
    }
}
