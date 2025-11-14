package com.socialnetwork.dto;

import com.socialnetwork.model.User;

public class AuthResponse {
    
    private String token;
    private String type = "Bearer";
    private UserDTO user;
    
    public AuthResponse(String token, User user) {
        this.token = token;
        this.user = new UserDTO(user);
    }
    
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public UserDTO getUser() { return user; }
    public void setUser(UserDTO user) { this.user = user; }
}