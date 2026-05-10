package com.gymtracker.model.dto.response;

public class LoginResponse {

    private String token;
    private String refreshToken;
    private UserInfoResponse user;

    public LoginResponse(String token, String refreshToken, UserInfoResponse user) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.user = user;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getRefreshToken() { return refreshToken; }
    public void setRefreshToken(String refreshToken) { this.refreshToken = refreshToken; }

    public UserInfoResponse getUser() { return user; }
    public void setUser(UserInfoResponse user) { this.user = user; }
}
