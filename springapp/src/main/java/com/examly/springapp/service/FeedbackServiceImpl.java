package com.examly.springapp.service;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

import com.examly.springapp.model.ErrorLog;
import com.examly.springapp.model.Feedback;
import com.examly.springapp.repository.ErrorLogRepo;
import com.examly.springapp.repository.FeedbackRepo;

/**
 * Service implementation for managing user feedback.
 * Provides operations to create, retrieve, delete, and list feedback entries.
 */
@Service
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackRepo feedbackRepo;
    private final ErrorLogRepo errorLogRepo;

    /**
     * Constructor-based dependency injection for repositories.
     *
     * @param feedbackRepo   Repository for Feedback entity
     * @param errorLogRepo   Repository for logging system actions
     */
    public FeedbackServiceImpl(FeedbackRepo feedbackRepo, ErrorLogRepo errorLogRepo) {
        this.feedbackRepo = feedbackRepo;
        this.errorLogRepo = errorLogRepo;
    }

    /**
     * Creates and saves a new feedback entry.
     * Logs the creation event for auditing.
     *
     * @param feedback Feedback object to be saved
     * @return Saved Feedback object or null if input is invalid
     */
    @Override
    public Feedback createFeedback(Feedback feedback) {
        if (feedback != null) {
            Feedback savedFeedback = feedbackRepo.save(feedback);

            errorLogRepo.save(new ErrorLog(
                    "INFO",
                    "DATABASE",
                    201,
                    "Feedback " + savedFeedback.getFeedbackId() + " created",
                    new Date(),
                    String.valueOf(savedFeedback.getUser().getUserId()),
                    "FeedbackService"
            ));

            return savedFeedback;
        }
        return null;
    }

    /**
     * Retrieves a feedback entry by its ID.
     *
     * @param feedbackId ID of the feedback
     * @return Feedback object or null if not found
     */
    @Override
    public Feedback getFeedbackById(Long feedbackId) {
        return feedbackRepo.findById(feedbackId).orElse(null);
    }

    /**
     * Retrieves all feedback entries.
     *
     * @return List of all Feedback objects
     */
    @Override
    public List<Feedback> getAllFeedbacks() {
        return feedbackRepo.findAll();
    }

    /**
     * Deletes a feedback entry by its ID.
     * Logs the deletion event for auditing.
     *
     * @param feedbackId ID of the feedback to delete
     * @return true if deletion is successful, false otherwise
     */
    @Override
    public boolean deleteFeedback(Long feedbackId) {
        Feedback feedback = feedbackRepo.findById(feedbackId).orElse(null);
        if (feedback != null) {
            long userId = feedback.getUser().getUserId();
            feedbackRepo.delete(feedback);

            errorLogRepo.save(new ErrorLog(
                    "INFO",
                    "DATABASE",
                    200,
                    "Feedback " + feedbackId + " deleted",
                    new Date(),
                    String.valueOf(userId),
                    "FeedbackService"
            ));

            return true;
        }
        return false;
    }

    /**
     * Retrieves all feedback entries submitted by a specific user.
     *
     * @param userId ID of the user
     * @return List of Feedback objects associated with the user
     */
    @Override
    public List<Feedback> getFeedbacksByUserId(Long userId) {
        return feedbackRepo.getFeedbacksByUserId(userId);
    }
}
