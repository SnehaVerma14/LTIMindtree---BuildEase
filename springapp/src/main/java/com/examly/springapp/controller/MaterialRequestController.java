package com.examly.springapp.controller;

import java.util.HashMap;
import java.util.List;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.examly.springapp.model.InsightsDTO;
import com.examly.springapp.model.MaterialRequest;
import com.examly.springapp.service.MaterialRequestService;

import jakarta.validation.Valid;

/**
 * REST controller for managing material requests.
 * Provides endpoints for creating, updating, retrieving, deleting requests,
 * and generating user insights.
 */
@RestController
@RequestMapping("/api/materialRequest")
public class MaterialRequestController {

    private final MaterialRequestService service;

    /**
     * Constructor-based dependency injection.
     *
     * @param service MaterialRequestService implementation
     */
    public MaterialRequestController(MaterialRequestService service) {
        this.service = service;
    }

    /**
     * Creates a new material request.
     * Accessible only by users with 'User' role.
     *
     * @param newMaterialRequest MaterialRequest object
     * @return ResponseEntity with created request or conflict status
     */
    @PreAuthorize("hasRole('User')")
    @PostMapping
    public ResponseEntity<MaterialRequest> addMaterialRequest(@Valid @RequestBody MaterialRequest newMaterialRequest) {
        MaterialRequest materialRequest = service.addMaterialRequest(newMaterialRequest);
        if (materialRequest != null) {
            return new ResponseEntity<>(materialRequest, HttpStatusCode.valueOf(201));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(409));
        }
    }

    /**
     * Retrieves a material request by its ID.
     *
     * @param materialRequestId ID of the request
     * @return ResponseEntity with request or not found status
     */
    @GetMapping("/{materialRequestId}")
    public ResponseEntity<MaterialRequest> getMaterialRequestById(@PathVariable long materialRequestId) {
        MaterialRequest materialRequest = service.getMaterialRequestById(materialRequestId);
        if (materialRequest != null) {
            return new ResponseEntity<>(materialRequest, HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
    }

    /**
     * Retrieves all material requests.
     * Accessible only by users with 'Admin' role.
     *
     * @return List of all material requests or bad request if empty
     */
    @PreAuthorize("hasRole('Admin')")
    @GetMapping
    public ResponseEntity<List<MaterialRequest>> getAllMaterialRequests() {
        List<MaterialRequest> materialRequests = service.getAllMaterialRequests();
        if (!materialRequests.isEmpty()) {
            return new ResponseEntity<>(materialRequests, HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(400));
        }
    }

    /**
     * Updates an existing material request.
     * Accessible only by users with 'Admin' role.
     *
     * @param materialRequestId ID of the request
     * @param newMaterialRequest Updated request data
     * @return Updated request or not found status
     */
    @PreAuthorize("hasRole('Admin')")
    @PutMapping("/{materialRequestId}")
    public ResponseEntity<MaterialRequest> updateMaterialRequest(
            @PathVariable long materialRequestId,
            @Valid @RequestBody MaterialRequest newMaterialRequest) {

        MaterialRequest materialRequest = service.updateMaterialRequest(materialRequestId, newMaterialRequest);
        if (materialRequest != null) {
            return new ResponseEntity<>(materialRequest, HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
    }

    /**
     * Deletes a material request by ID.
     * Accessible only by users with 'User' role.
     *
     * @param materialRequestId ID of the request
     * @return HTTP 200 if deleted, 404 if not found
     */
    @PreAuthorize("hasRole('User')")
    @DeleteMapping("/{materialRequestId}")
    public ResponseEntity<Void> deleteMaterialRequest(@PathVariable Long materialRequestId) {
        boolean deleted = service.deleteMaterialRequest(materialRequestId);
        if (deleted) {
            return new ResponseEntity<>(HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
    }

    /**
     * Retrieves all material requests submitted by a specific user.
     * Accessible only by users with 'User' role.
     *
     * @param userId ID of the user
     * @return List of requests or bad request if empty
     */
    @PreAuthorize("hasRole('User')")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<MaterialRequest>> getMaterialRequestsByUserId(@PathVariable long userId) {
        List<MaterialRequest> materialRequests = service.getMaterialRequestsByUserId(userId);
        if (!materialRequests.isEmpty()) {
            return new ResponseEntity<>(materialRequests, HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(400));
        }
    }

    /**
     * Retrieves insights for all users based on their material requests.
     * Accessible only by users with 'Admin' role.
     *
     * @return List of insights mapped by user ID or bad request if empty
     */
    @PreAuthorize("hasRole('Admin')")
    @GetMapping("/admin/insights")
    public ResponseEntity<List<HashMap<Long, InsightsDTO>>> getUserInsights() {
        List<HashMap<Long, InsightsDTO>> insights = service.getAllUserInsights();
        if (insights.isEmpty()) {
            return new ResponseEntity<>(HttpStatusCode.valueOf(400));
        }
        return new ResponseEntity<>(insights, HttpStatusCode.valueOf(200));
    }
}
