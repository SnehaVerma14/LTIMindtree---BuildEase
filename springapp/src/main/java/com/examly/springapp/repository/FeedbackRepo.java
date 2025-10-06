package com.examly.springapp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.examly.springapp.model.Feedback;

public interface FeedbackRepo extends JpaRepository<Feedback,Long> {

    @Query("From Feedback f where f.user.userId = :userId")
    List<Feedback> getFeedbacksByUserId(Long userId);


}
