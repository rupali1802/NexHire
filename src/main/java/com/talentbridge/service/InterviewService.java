package com.talentbridge.service;

import com.talentbridge.entity.Interview;
import com.talentbridge.entity.Application;
import com.talentbridge.entity.User;
import com.talentbridge.repository.InterviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class InterviewService {

    private final InterviewRepository interviewRepository;
    private final NotificationService notificationService;

    public InterviewService(InterviewRepository interviewRepository, NotificationService notificationService) {
        this.interviewRepository = interviewRepository;
        this.notificationService = notificationService;
    }

    public Interview scheduleInterview(Application application, Interview interview) {
        interview.setApplication(application);
        Interview saved = interviewRepository.save(interview);

        notificationService.createNotification(
                "Interview Scheduled",
                "Your interview for '" + application.getJob().getTitle() + "' has been scheduled for " + interview.getScheduledAt().toString(),
                application.getUser()
        );

        return saved;
    }

    public List<Interview> getStudentInterviews(User student) {
        return interviewRepository.findByUserId(student.getId());
    }
}
