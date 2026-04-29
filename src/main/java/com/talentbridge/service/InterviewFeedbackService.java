package com.talentbridge.service;

import com.talentbridge.entity.InterviewFeedback;
import com.talentbridge.entity.Application;
import com.talentbridge.repository.InterviewFeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InterviewFeedbackService {

    private final InterviewFeedbackRepository feedbackRepository;
    private final NotificationService notificationService;

    public InterviewFeedbackService(InterviewFeedbackRepository feedbackRepository, NotificationService notificationService) {
        this.feedbackRepository = feedbackRepository;
        this.notificationService = notificationService;
    }

    public InterviewFeedback submitFeedback(Application application, InterviewFeedback feedback) {
        feedback.setApplication(application);
        InterviewFeedback saved = feedbackRepository.save(feedback);

        notificationService.createNotification(
                "Interview Feedback Received",
                "Employer has submitted feedback for your interview for '" + application.getJob().getTitle() + "'.",
                application.getUser()
        );

        return saved;
    }

    public InterviewFeedback getFeedback(Long applicationId) {
        return feedbackRepository.findByApplicationId(applicationId).orElse(null);
    }
}
