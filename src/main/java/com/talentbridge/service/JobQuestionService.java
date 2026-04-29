package com.talentbridge.service;

import com.talentbridge.entity.JobQuestion;
import com.talentbridge.entity.Job;
import com.talentbridge.entity.User;
import com.talentbridge.repository.JobQuestionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class JobQuestionService {

    private final JobQuestionRepository questionRepository;
    private final NotificationService notificationService;

    public JobQuestionService(JobQuestionRepository questionRepository, NotificationService notificationService) {
        this.questionRepository = questionRepository;
        this.notificationService = notificationService;
    }

    public JobQuestion askQuestion(Job job, User asker, String questionText) {
        JobQuestion question = new JobQuestion();
        question.setJob(job);
        question.setAsker(asker);
        question.setQuestionText(questionText);
        JobQuestion saved = questionRepository.save(question);

        notificationService.createNotification(
                "New Question on Job Post",
                asker.getFullName() + " asked a question on your job '" + job.getTitle() + "'.",
                job.getEmployer()
        );

        return saved;
    }

    public JobQuestion answerQuestion(Long questionId, String answerText) {
        JobQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));
        question.setAnswerText(answerText);
        JobQuestion saved = questionRepository.save(question);

        notificationService.createNotification(
                "Question Answered",
                "Your question on '" + question.getJob().getTitle() + "' has been answered.",
                question.getAsker()
        );

        return saved;
    }

    public List<JobQuestion> getJobQuestions(Long jobId) {
        return questionRepository.findByJobIdOrderByCreatedAtDesc(jobId);
    }
}
