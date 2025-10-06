package com.examly.springapp.model;

import java.util.List;

public class InsightsDTO {


    private int totalRequests;
    private int highUrgencyCounts;
    private int pendingRequests;
    private Long userId;
    private String username;
    private String email;
    private List<OrderDTO> orders;
    
    public InsightsDTO(int totalRequests, int highUrgencyCounts, int pendingRequests, Long userId, String username,
            String email, List<OrderDTO> orders) {
        this.totalRequests = totalRequests;
        this.highUrgencyCounts = highUrgencyCounts;
        this.pendingRequests = pendingRequests;
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.orders = orders;
    }
    public int getTotalRequests() {
        return totalRequests;
    }
    public void setTotalRequests(int totalRequests) {
        this.totalRequests = totalRequests;
    }
    public int getHighUrgencyCounts() {
        return highUrgencyCounts;
    }
    public void setHighUrgencyCounts(int highUrgencyCounts) {
        this.highUrgencyCounts = highUrgencyCounts;
    }
    public int getPendingRequests() {
        return pendingRequests;
    }
    public void setPendingRequests(int pendingRequests) {
        this.pendingRequests = pendingRequests;
    }
    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }

    public List<OrderDTO> getOrders() {
        return orders;
    }
    public void setOrders(List<OrderDTO> orders) {
        this.orders = orders;
    }

}
