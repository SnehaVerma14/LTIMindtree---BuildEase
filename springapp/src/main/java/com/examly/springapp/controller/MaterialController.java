package com.examly.springapp.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.examly.springapp.exceptions.MaterialDeletionException;
import com.examly.springapp.model.Material;
import com.examly.springapp.service.MaterialService;

import jakarta.validation.Valid;

/**
 * REST controller for managing Material entities.
 * Provides endpoints for CRUD operations with role-based access control.
 */
@RestController
@RequestMapping("/api/material")
public class MaterialController {

    private final MaterialService service;

    /**
     * Constructor-based dependency injection.
     *
     * @param service MaterialService implementation
     */
    public MaterialController(MaterialService service) {
        this.service = service;
    }

    /**
     * Adds a new material to the system.
     * Accessible only by users with 'Admin' role.
     *
     * @param newMaterial Material object to be added
     * @return ResponseEntity with created Material and HTTP status
     */
    @PreAuthorize("hasRole('Admin')")
    @PostMapping
    public ResponseEntity<Material> addMaterial(@Valid @RequestBody Material newMaterial) {
        Material material = service.addMaterial(newMaterial);
        if (material != null) {
            return new ResponseEntity<>(material, HttpStatusCode.valueOf(201));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(409));
        }
    }

    /**
     * Retrieves a material by its ID.
     *
     * @param materialId ID of the material
     * @return ResponseEntity with Material object or 404 if not found
     */
    @GetMapping("/{materialId}")
    public ResponseEntity<Material> getMaterialById(@PathVariable long materialId) {
        Material material = service.getMaterialById(materialId);
        if (material != null) {
            return new ResponseEntity<>(material, HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
    }

    /**
     * Retrieves all materials with pagination and sorting.
     *
     * @param pageNo   Page number (default: 0)
     * @param pageSize Page size (default: 4)
     * @param sortBy   Field to sort by (default: materialId)
     * @return Paginated list of materials
     */
    @GetMapping
    public ResponseEntity<Page<Material>> getAllMaterials(
            @RequestParam(defaultValue = "0") Integer pageNo,
            @RequestParam(defaultValue = "4") Integer pageSize,
            @RequestParam(defaultValue = "materialId") String sortBy) {

        Pageable pageable = PageRequest.of(pageNo, pageSize, Sort.by(sortBy));
        Page<Material> materials = service.getAllMaterials(pageable);
        if (!materials.isEmpty()) {
            return new ResponseEntity<>(materials, HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(400));
        }
    }

    /**
     * Updates an existing material.
     * Accessible only by users with 'Admin' role.
     *
     * @param materialId  ID of the material to update
     * @param newMaterial Updated material data
     * @return Updated Material or 404 if not found
     */
    @PreAuthorize("hasRole('Admin')")
    @PutMapping("/{materialId}")
    public ResponseEntity<Material> updateMaterial(
            @PathVariable long materialId,
            @Valid @RequestBody Material newMaterial) {

        Material material = service.updateMaterial(materialId, newMaterial);
        if (material != null) {
            return new ResponseEntity<>(material, HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
    }

    /**
     * Deletes a material by its ID.
     * Accessible only by users with 'Admin' role.
     *
     * @param materialId ID of the material to delete
     * @return HTTP 200 if successful, 500 with error message if failed
     */
    @PreAuthorize("hasRole('Admin')")
    @DeleteMapping("/{materialId}")
    public ResponseEntity<?> deleteMaterial(@PathVariable long materialId) {
        try {
            service.deleteMaterial(materialId);
            return new ResponseEntity<>(HttpStatusCode.valueOf(200));
        } catch (MaterialDeletionException e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatusCode.valueOf(500));
        } catch (DataIntegrityViolationException e) {
            return new ResponseEntity<>(
                    "Material deletion failed due to foreign key constraint",
                    HttpStatusCode.valueOf(500)
            );
        }
    }
}
