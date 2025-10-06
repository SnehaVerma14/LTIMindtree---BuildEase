package com.examly.springapp.service;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.examly.springapp.exceptions.DuplicateMaterialException;
import com.examly.springapp.exceptions.MaterialDeletionException;
import com.examly.springapp.model.ErrorLog;
import com.examly.springapp.model.Material;
import com.examly.springapp.repository.ErrorLogRepo;
import com.examly.springapp.repository.MaterialRepo;

/**
 * Service implementation for managing materials.
 * Provides CRUD operations with validation and logging.
 */
@Service
public class MaterialServiceImpl implements MaterialService {

    private final MaterialRepo materialRepo;
    private final ErrorLogRepo errorLogRepo;

    /**
     * Constructor-based dependency injection.
     *
     * @param materialRepo  Repository for Material entity
     * @param errorLogRepo  Repository for logging errors and actions
     */
    public MaterialServiceImpl(MaterialRepo materialRepo, ErrorLogRepo errorLogRepo) {
        this.materialRepo = materialRepo;
        this.errorLogRepo = errorLogRepo;
    }

    /**
     * Adds a new material after checking for duplicate names.
     *
     * @param material Material object to be added
     * @return Saved Material object
     * @throws DuplicateMaterialException if material name already exists
     */
    @Override
    public Material addMaterial(Material material) {
        List<Material> allMaterials = materialRepo.findAll();
        for (Material m : allMaterials) {
            if (m.getMaterialName().equalsIgnoreCase(material.getMaterialName())) {
                throw new DuplicateMaterialException("Duplicate material name found");
            }
        }

        Material savedMaterial = materialRepo.save(material);

        // Log material creation
        errorLogRepo.save(new ErrorLog(
                "INFO",
                "DATABASE",
                201,
                "Material " + savedMaterial.getMaterialId() + " created",
                new Date(),
                "Admin",
                "MaterialService"
        ));

        return savedMaterial;
    }

    /**
     * Retrieves a material by its ID.
     *
     * @param materialId ID of the material
     * @return Material object or null if not found
     */
    @Override
    public Material getMaterialById(Long materialId) {
        return materialRepo.findById(materialId).orElse(null);
    }

    /**
     * Retrieves all materials with pagination support.
     *
     * @param pageable Pageable object for pagination
     * @return Page of Material objects
     */
    @Override
    public Page<Material> getAllMaterials(Pageable pageable) {
        return materialRepo.findAll(pageable);
    }

    /**
     * Updates an existing material by ID.
     *
     * @param materialId ID of the material to update
     * @param material   Updated material data
     * @return Updated Material object or null if not found
     */
    @Override
    public Material updateMaterial(Long materialId, Material material) {
        Material existing = materialRepo.findById(materialId).orElse(null);
        if (existing != null) {
            existing.setAvailabilityStatus(material.getAvailabilityStatus());
            existing.setCategory(material.getCategory());
            existing.setDescription(material.getDescription());
            existing.setMaterialName(material.getMaterialName());
            existing.setPhoto(material.getPhoto());
            existing.setPricePerUnit(material.getPricePerUnit());
            existing.setUnitType(material.getUnitType());

            materialRepo.save(existing);

            // Log material update
            errorLogRepo.save(new ErrorLog(
                    "INFO",
                    "DATABASE",
                    200,
                    "Material " + existing.getMaterialId() + " updated",
                    new Date(),
                    "Admin",
                    "MaterialService"
            ));

            return existing;
        }
        return null;
    }

    /**
     * Deletes a material by ID.
     *
     * @param materialId ID of the material to delete
     * @return true if deletion is successful
     * @throws MaterialDeletionException if material is not found
     */
    @Override
    public Boolean deleteMaterial(Long materialId) {
        Material existing = materialRepo.findById(materialId)
                .orElseThrow(() -> new MaterialDeletionException("Material with ID " + materialId + " not found"));

        materialRepo.delete(existing);

        // Log material deletion
        errorLogRepo.save(new ErrorLog(
                "INFO",
                "DATABASE",
                200,
                "Material " + materialId + " deleted",
                new Date(),
                "Admin",
                "MaterialService"
        ));

        return true;
    }
}
