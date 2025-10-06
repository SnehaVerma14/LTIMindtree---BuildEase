package com.examly.springapp.model;

public class OrderDTO {
    private String materialName;
    private double quantity;
    private String status;

    public OrderDTO(String materialName, double quantity, String status) {
        this.materialName = materialName;
        this.quantity = quantity;
        this.status = status;
    }

    public String getMaterialName() {
        return materialName;
    }

    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    

    
}

