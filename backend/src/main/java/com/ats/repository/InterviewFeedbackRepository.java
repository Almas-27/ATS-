package com.ats.repository;

import com.ats.entity.InterviewFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InterviewFeedbackRepository extends JpaRepository<InterviewFeedback, Long> {
    List<InterviewFeedback> findByInterviewIdOrderBySubmittedAtDesc(Long interviewId);
    boolean existsByInterviewIdAndReviewerId(Long interviewId, Long reviewerId);
}
