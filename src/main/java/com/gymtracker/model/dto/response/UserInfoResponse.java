package com.gymtracker.model.dto.response;

import com.gymtracker.model.entity.User;
import java.time.LocalDateTime;

public class UserInfoResponse {

    private Long id;
    private String username;
    private String email;
    private String displayName;
    private String avatarUrl;
    private LocalDateTime createdAt;

    public static UserInfoResponse fromEntity(User user) {
        UserInfoResponse resp = new UserInfoResponse();
        resp.id = user.getId();
        resp.username = user.getUsername();
        resp.email = user.getEmail();
        resp.displayName = user.getDisplayName();
        resp.avatarUrl = user.getAvatarUrl();
        resp.createdAt = user.getCreatedAt();
        return resp;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
