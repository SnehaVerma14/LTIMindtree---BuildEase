package com.examly.springapp.controller;

import java.util.List;

import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.examly.springapp.model.Feedback;
import com.examly.springapp.service.FeedbackService;

/**
 * REST controller for managing user feedback.
 * Provides endpoints for creating, retrieving, and deleting feedback entries.
 */
@RestController
@RequestMapping("/api/feedback")
public class FeedbackController {

    private final FeedbackService service;

    /**
     * Constructor-based dependency injection.
     *
     * @param service FeedbackService implementation
     */
    public FeedbackController(FeedbackService service) {
        this.service = service;
    }

    /**
     * Creates a new feedback entry.
     * Accessible only by users with 'User' role.
     *
     * @param newFeedback Feedback object submitted by the user
     * @return ResponseEntity with created Feedback and HTTP status
     */
    @PreAuthorize("hasRole('User')")
    @PostMapping
    public ResponseEntity<Feedback> createFeedback(@RequestBody Feedback newFeedback) {
        Feedback feedback = service.createFeedback(newFeedback);
        if (feedback != null) {
            return new ResponseEntity<>(feedback, HttpStatusCode.valueOf(201));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(409));
        }
    }

    /**
     * Retrieves a feedback entry by its ID.
     * Accessible only by users with 'User' role.
     *
     * @param feedbackId ID of the feedback
     * @return ResponseEntity with Feedback object or 404 if not found
     */
    @PreAuthorize("hasRole('User')")
    @GetMapping("/{feedbackId}")
    public ResponseEntity<Feedback> getFeedbackById(@PathVariable long feedbackId) {
        Feedback feedback = service.getFeedbackById(feedbackId);
        if (feedback != null) {
            return new ResponseEntity<>(feedback, HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
    }

    /**
     * Retrieves all feedback entries.
     *
     * @return List of all Feedback objects or 400 if empty
     */
    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedbacks() {
        List<Feedback> feedbacks = service.getAllFeedbacks();
        if (!feedbacks.isEmpty()) {
            return new ResponseEntity<>(feedbacks, HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(400));
        }
    }

    /**
     * Retrieves all feedback entries submitted by a specific user.
     * Accessible only by users with 'User' role.
     *
     * @param userId ID of the user
     * @return List of Feedback objects or 404 if none found
     */
    @PreAuthorize("hasRole('User')")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Feedback>> getFeedbacksByUserId(@PathVariable long userId) {
        List<Feedback> feedbacks = service.getFeedbacksByUserId(userId);
        if (!feedbacks.isEmpty()) {
            return new ResponseEntity<>(feedbacks, HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
    }

    /**
     * Deletes a feedback entry by its ID.
     * Accessible only by users with 'User' role.
     *
     * @param feedbackId ID of the feedback to delete
     * @return HTTP 200 if successful, 404 if not found
     */
    @PreAuthorize("hasRole('User')")
    @DeleteMapping("/{feedbackId}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable Long feedbackId) {
        boolean deleted = service.deleteFeedback(feedbackId);
        if (deleted) {
            return new ResponseEntity<>(HttpStatusCode.valueOf(200));
        } else {
            return new ResponseEntity<>(HttpStatusCode.valueOf(404));
        }
    }
}
