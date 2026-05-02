package com.talentbridge.service;

import com.talentbridge.entity.SavedJob;
import com.talentbridge.repository.SavedJobRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class ScheduledTaskService {

    private final SavedJobRepository savedJobRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    public ScheduledTaskService(SavedJobRepository savedJobRepository, 
                                NotificationService notificationService,
                                EmailService emailService) {
        this.savedJobRepository = savedJobRepository;
        this.notificationService = notificationService;
        this.emailService = emailService;
    }

    // Runs every day at 8:00 AM
    @Scheduled(cron = "0 0 8 * * *")
    public void sendDeadlineReminders() {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<SavedJob> expiringSoon = savedJobRepository.findByJobApplicationDeadline(tomorrow);

        for (SavedJob saved : expiringSoon) {
            String title = "Deadline Reminder: " + saved.getJob().getTitle();
            String message = "Hurry! The application deadline for '" + saved.getJob().getTitle() + 
                             "' at " + (saved.getJob().getEmployer().getCompany() != null ? saved.getJob().getEmployer().getCompany() : "the employer") + 
                             " is tomorrow (" + tomorrow + "). Apply now before it's too late!";
            
            notificationService.createNotification(title, message, saved.getUser());
            
            // Sending real email reminder
            emailService.sendSimpleMessage(saved.getUser().getEmail(), title, message);
        }
    }
}
