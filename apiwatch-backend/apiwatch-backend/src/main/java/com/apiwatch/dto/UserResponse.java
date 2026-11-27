
package com.apiwatch.dto;

import java.time.LocalDateTime;

public class UserResponse {

    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private Integer isActive;
    private LocalDateTime createdAt;

    public UserResponse(Long userId, String fullName,
                        String email, String role,
                        Integer isActive, LocalDateTime createdAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.isActive = isActive;
        this.createdAt = createdAt;
    }

    public Long getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public Integer getIsActive() { return isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
