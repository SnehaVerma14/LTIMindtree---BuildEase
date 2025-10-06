package com.examly.springapp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@Entity
public class Material {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long materialId;

    @Column(nullable = false)
    @Size(min = 4,max=30,message = "material name can only be of 4-30 characters")
    private String materialName;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    @NotEmpty(message= "Photo is required")
    private String photo;
    

   
    @Column(nullable = false)
    @Size(min = 4,max=250,message = "Description can only be of 4-250 characters")
    private String description;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    @Min(0)
    private double pricePerUnit;

    @Column(nullable = false)
    private String unitType;

    @Column(nullable = false)
    private String availabilityStatus;
    
    public long getMaterialId() {
        return materialId;
    }
    public void setMaterialId(long materialId) {
        this.materialId = materialId;
    }
    public String getMaterialName() {
        return materialName;
    }
    public void setMaterialName(String materialName) {
        this.materialName = materialName;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }
    public double getPricePerUnit() {
        return pricePerUnit;
    }
    public void setPricePerUnit(double pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
    }
    public String getUnitType() {
        return unitType;
    }
    public void setUnitType(String unitType) {
        this.unitType = unitType;
    }
    public String getAvailabilityStatus() {
        return availabilityStatus;
    }
    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }
    public Material() {
    }
    public Material(long materialId) {
        this.materialId = materialId;
    }
    public String getPhoto() {
        return photo;
    }
    public void setPhoto(String photo) {
        this.photo = photo;
    }
    public Material(long materialId, String materialName, String photo, String description, String category,
            double pricePerUnit, String unitType, String availabilityStatus) {
        this.materialId = materialId;
        this.materialName = materialName;
        this.photo = photo;
        this.description = description;
        this.category = category;
        this.pricePerUnit = pricePerUnit;
        this.unitType = unitType;
        this.availabilityStatus = availabilityStatus;
    }



    

}
