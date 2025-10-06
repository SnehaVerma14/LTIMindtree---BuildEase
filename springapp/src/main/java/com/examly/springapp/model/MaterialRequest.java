package com.examly.springapp.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;

@Entity
public class MaterialRequest {
    @Id
    @GeneratedValue(strategy=GenerationType.AUTO)
    private long materialRequestId;

    @ManyToOne
    @JoinColumn(name="userId",nullable = false)
   
    private User user;

    @ManyToOne
    @JoinColumn(name="materialId",nullable = false)
  
    private Material material;

    @Column(nullable = false)
    @Min(1)
    private double quantity;

    @Column(nullable = false)
    private String urgencyLevel;

    @Column(nullable = false)
    private LocalDate requestDate;

    @Column(nullable = false)
    @Future(message = "The event date must be in the future.")
    private LocalDate preferredDeliveryDate;

    @Column(nullable = false)
    private String timeSlot;

    @Column(nullable = false)
    private String status;

    @Column(nullable = false)
    private String deliveryAddress;
    @Min(10)
    @Column(nullable = false)
    private String contactNumber;



   
    private String comments;

    public long getMaterialRequestId() {
        return materialRequestId;
    }
    public void setMaterialRequestId(long materialRequestId) {
        this.materialRequestId = materialRequestId;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public Material getMaterial() {
        return material;
    }
    public void setMaterial(Material material) {
        this.material = material;
    }
    public double getQuantity() {
        return quantity;
    }
    public void setQuantity(double quantity) {
        this.quantity = quantity;
    }
    public String getUrgencyLevel() {
        return urgencyLevel;
    }
    public void setUrgencyLevel(String urgencyLevel) {
        this.urgencyLevel = urgencyLevel;
    }
    public LocalDate getRequestDate() {
        return requestDate;
    }
    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
    }
    public LocalDate getPreferredDeliveryDate() {
        return preferredDeliveryDate;
    }
    public void setPreferredDeliveryDate(LocalDate preferredDeliveryDate) {
        this.preferredDeliveryDate = preferredDeliveryDate;
    }
    public String getTimeSlot() {
        return timeSlot;
    }
    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public String getDeliveryAddress() {
        return deliveryAddress;
    }
    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }
    public String getContactNumber() {
        return contactNumber;
    }
    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }
    public String getComments() {
        return comments;
    }
    public void setComments(String comments) {
        this.comments = comments;
    }



}
 