package com.examly.springapp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.examly.springapp.model.Material;

public interface MaterialRepo extends JpaRepository<Material,Long>{

    Page<Material> findAll(Pageable pageable);
    Page<Material> findByMaterialNameContaining(String name, Pageable pageable);

}
