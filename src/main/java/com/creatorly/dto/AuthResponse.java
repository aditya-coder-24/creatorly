package com.creatorly.dto;

public class AuthResponse {
    private Long userId;
    private String fullName;
    private String username;
    private String email;
    private boolean profileCompleted;
    private String message;

    public AuthResponse() {}
    public AuthResponse(Long userId, String fullName, String username, String email, boolean profileCompleted, String message) {
        this.userId = userId;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
        this.profileCompleted = profileCompleted;
        this.message = message;
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public boolean isProfileCompleted() { return profileCompleted; }
    public void setProfileCompleted(boolean profileCompleted) { this.profileCompleted = profileCompleted; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
