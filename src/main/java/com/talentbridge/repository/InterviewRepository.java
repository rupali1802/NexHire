package com.talentbridge.repository;

import com.talentbridge.entity.Interview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {
    @Query("SELECT i FROM Interview i WHERE i.application.user.id = :userId ORDER BY i.scheduledAt ASC")
    List<Interview> findByUserId(Long userId);
}
