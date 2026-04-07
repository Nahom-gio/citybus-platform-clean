package com.citybus.dto;

import java.util.Set;

public class UserProfileDto {
    private Long id;
    private String username;
    private String displayName;
    private Set<String> roles;

    public UserProfileDto(Long id, String username, String displayName, Set<String> roles) {
        this.id = id;
        this.username = username;
        this.displayName = displayName;
        this.roles = roles;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Set<String> getRoles() {
        return roles;
    }
}
