package com.examly.springapp.service;

import java.util.HashMap;
import java.util.List;
import com.examly.springapp.model.InsightsDTO;
import com.examly.springapp.model.MaterialRequest;

public interface MaterialRequestService {
    MaterialRequest addMaterialRequest(MaterialRequest materialRequest);
    MaterialRequest getMaterialRequestById(Long materialRequestId);
    List<MaterialRequest> getAllMaterialRequests();
    MaterialRequest  updateMaterialRequest(Long materialRequestId,MaterialRequest materialRequest );
    boolean deleteMaterialRequest(Long materialRequestId);
    List<MaterialRequest> getMaterialRequestsByUserId(Long userId);
    List<HashMap<Long,InsightsDTO>> getAllUserInsights();

}
