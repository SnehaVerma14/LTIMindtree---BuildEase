package com.examly.springapp.model;



public class LoginDTO {
    private Long userId;
    private String jwtToken;
    private String userRole;
    private String username;
    private String email;
    private String password;

    public LoginDTO() {}

    public LoginDTO(String email, String password) {

        this.email = email;
        this.password = password;
    }

    public LoginDTO(String email){
        this.email = email;
    }
    public LoginDTO(Long userId, String username, String jwtToken, String userRole) {
        this.userId = userId;
        this.username = username;
        this.jwtToken = jwtToken;
        this.userRole = userRole;
      
    }
    

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public String getJwtToken() {
        return jwtToken;
    }
    public void setJwtToken(String jwtToken) {
        this.jwtToken = jwtToken;
    }
    public String getUserRole() {
        return userRole;
    }
    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    
    
    
}
