package com.examly.springapp.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import org.springframework.stereotype.Service;

import com.examly.springapp.exceptions.MaterialRequestException;
import com.examly.springapp.model.ErrorLog;
import com.examly.springapp.model.InsightsDTO;
import com.examly.springapp.model.MaterialRequest;
import com.examly.springapp.model.OrderDTO;
import com.examly.springapp.model.User;
import com.examly.springapp.repository.ErrorLogRepo;
import com.examly.springapp.repository.MaterialRequestRepo;
import com.examly.springapp.repository.UserRepo;

/**
 * Service implementation for handling material requests.
 * Includes operations for creating, updating, deleting, and retrieving requests,
 * as well as generating user insights.
 */
@Service
public class MaterialRequestServiceImpl implements MaterialRequestService {

    private final MaterialRequestRepo materialRequestRepo;
    private final UserRepo userRepo;
    private final ErrorLogRepo errLogRepo;

    /**
     * Constructor-based dependency injection.
     */
    public MaterialRequestServiceImpl(MaterialRequestRepo materialRequestRepo, UserRepo userRepo,
                                      ErrorLogRepo errLogRepo) {
        this.materialRequestRepo = materialRequestRepo;
        this.userRepo = userRepo;
        this.errLogRepo = errLogRepo;
    }

    /**
     * Adds a new material request after validating input.
     *
     * @param materialRequest MaterialRequest object to be added
     * @return Saved MaterialRequest object
     * @throws MaterialRequestException if validation fails
     */
    @Override
    public MaterialRequest addMaterialRequest(MaterialRequest materialRequest) {
        if (materialRequest == null) {
            return null;
        }

        if (materialRequest.getQuantity() <= 0) {
            throw new MaterialRequestException("Quantity must be greater than 0");
        }

        if (materialRequest.getPreferredDeliveryDate() == null) {
            throw new MaterialRequestException("Preferred delivery date is required");
        }

        if (materialRequest.getPreferredDeliveryDate().isBefore(LocalDate.now())) {
            throw new MaterialRequestException("Preferred delivery date must be after today's date");
        }

        MaterialRequest savedRequest = materialRequestRepo.save(materialRequest);

        // Log creation
        errLogRepo.save(new ErrorLog(
                "INFO",
                "DATABASE",
                201,
                "Material Request " + savedRequest.getMaterialRequestId() + " Created",
                new Date(),
                String.valueOf(savedRequest.getUser().getUserId()),
                "MaterialRequestService"
        ));

        return savedRequest;
    }

    /**
     * Retrieves a material request by its ID.
     *
     * @param materialRequestId ID of the request
     * @return MaterialRequest object or null if not found
     */
    @Override
    public MaterialRequest getMaterialRequestById(Long materialRequestId) {
        return materialRequestRepo.findById(materialRequestId).orElse(null);
    }

    /**
     * Retrieves all material requests.
     *
     * @return List of MaterialRequest objects
     */
    @Override
    public List<MaterialRequest> getAllMaterialRequests() {
        return materialRequestRepo.findAll();
    }

    /**
     * Updates an existing material request.
     *
     * @param materialRequestId ID of the request to update
     * @param materialRequest   Updated request data
     * @return Updated MaterialRequest object or null if not found
     */
    @Override
    public MaterialRequest updateMaterialRequest(Long materialRequestId, MaterialRequest materialRequest) {
        MaterialRequest existing = materialRequestRepo.findById(materialRequestId).orElse(null);
        if (existing != null) {
            existing.setComments(materialRequest.getComments());
            existing.setContactNumber(materialRequest.getContactNumber());
            existing.setDeliveryAddress(materialRequest.getDeliveryAddress());
            existing.setPreferredDeliveryDate(materialRequest.getPreferredDeliveryDate());
            existing.setQuantity(materialRequest.getQuantity());
            existing.setRequestDate(materialRequest.getRequestDate());
            existing.setStatus(materialRequest.getStatus());
            existing.setTimeSlot(materialRequest.getTimeSlot());
            existing.setUrgencyLevel(materialRequest.getUrgencyLevel());

            materialRequestRepo.save(existing);

            // Log update
            errLogRepo.save(new ErrorLog(
                    "INFO",
                    "DATABASE",
                    200,
                    "Material Request " + existing.getMaterialRequestId() + " Updated",
                    new Date(),
                    String.valueOf(existing.getUser().getUserId()),
                    "MaterialRequestService"
            ));

            return existing;
        }
        return null;
    }

    /**
     * Deletes a material request by ID.
     *
     * @param materialRequestId ID of the request to delete
     * @return true if deletion is successful, false otherwise
     */
    @Override
    public boolean deleteMaterialRequest(Long materialRequestId) {
        MaterialRequest existing = materialRequestRepo.findById(materialRequestId).orElse(null);
        if (existing != null) {
            long userId = existing.getUser().getUserId();
            materialRequestRepo.delete(existing);

            // Log deletion
            errLogRepo.save(new ErrorLog(
                    "INFO",
                    "DATABASE",
                    200,
                    "Material Request " + materialRequestId + " Deleted",
                    new Date(),
                    String.valueOf(userId),
                    "MaterialRequestService"
            ));

            return true;
        }
        return false;
    }

    /**
     * Retrieves all material requests for a specific user.
     *
     * @param userId ID of the user
     * @return List of MaterialRequest objects
     */
    @Override
    public List<MaterialRequest> getMaterialRequestsByUserId(Long userId) {
        return materialRequestRepo.getMaterialRequestsByUserId(userId);
    }

    /**
     * Generates insights for all users with role "User".
     * Includes total requests, urgent requests, pending requests, and order summaries.
     *
     * @return List of insights mapped by user ID
     */
    @Override
    public List<HashMap<Long, InsightsDTO>> getAllUserInsights() {
        List<User> users = userRepo.findByUserRole("User");
        List<HashMap<Long, InsightsDTO>> insights = new ArrayList<>();

        for (User user : users) {
            HashMap<Long, InsightsDTO> insight = new HashMap<>();
            List<MaterialRequest> requests = materialRequestRepo.getMaterialRequestsByUserId(user.getUserId());

            int totalCount = requests.size();
            int urgencyCount = 0;
            int pendingCount = 0;
            List<OrderDTO> orders = new ArrayList<>();

            for (MaterialRequest request : requests) {
                if ("High".equalsIgnoreCase(request.getUrgencyLevel())) {
                    urgencyCount++;
                }
                if ("Pending".equalsIgnoreCase(request.getStatus())) {
                    pendingCount++;
                }

                orders.add(new OrderDTO(
                        request.getMaterial().getMaterialName(),
                        request.getQuantity(),
                        request.getStatus()
                ));
            }

            InsightsDTO dto = new InsightsDTO(
                    totalCount,
                    urgencyCount,
                    pendingCount,
                    user.getUserId(),
                    user.getUsername(),
                    user.getEmail(),
                    orders
            );

            insight.put(user.getUserId(), dto);
            insights.add(insight);
        }

        return insights;
    }
}
