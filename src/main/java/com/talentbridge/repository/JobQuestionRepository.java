package com.talentbridge.repository;

import com.talentbridge.entity.JobQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobQuestionRepository extends JpaRepository<JobQuestion, Long> {
    List<JobQuestion> findByJobIdOrderByCreatedAtDesc(Long jobId);
}
