package com.examly.springapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.examly.springapp.model.MaterialRequest;

public interface MaterialRequestRepo extends JpaRepository<MaterialRequest,Long> {

    @Query("from MaterialRequest m where m.user.userId =:userId")
    List<MaterialRequest> getMaterialRequestsByUserId(Long userId);



}
