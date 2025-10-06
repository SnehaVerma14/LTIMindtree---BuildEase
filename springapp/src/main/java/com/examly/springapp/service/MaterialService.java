package com.examly.springapp.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.examly.springapp.model.Material;

public interface MaterialService {

    Material addMaterial(Material material);
    Material getMaterialById(Long materialId);
    Page<Material> getAllMaterials(Pageable pageable);
    Material updateMaterial(Long materialId,Material material);
    Boolean deleteMaterial(Long materialId);

    

}
