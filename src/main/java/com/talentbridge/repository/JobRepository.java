package com.talentbridge.repository;

import com.talentbridge.entity.Job;
import com.talentbridge.entity.User;
import com.talentbridge.enums.JobType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Repository
public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByEmployerOrderByPostedAtDesc(User employer);

    Page<Job> findByActiveTrueOrderByPostedAtDesc(Pageable pageable);

    @Query("SELECT j FROM Job j WHERE j.active = true " +
           "AND (:keyword IS NULL OR :keyword = '' OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(j.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(j.skillsRequired) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:location IS NULL OR :location = '' OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
           "AND (:jobType IS NULL OR j.jobType = :jobType OR (:jobType = com.talentbridge.enums.JobType.REMOTE AND LOWER(j.location) = 'remote')) " +
           "AND (:experienceLevel IS NULL OR :experienceLevel = '' OR j.experienceLevel = :experienceLevel) " +
           "AND (:salaryMin IS NULL OR j.salaryMax >= :salaryMin) " +
           "AND (:salaryMax IS NULL OR j.salaryMin <= :salaryMax) " +
           "ORDER BY j.postedAt DESC")
    Page<Job> searchJobs(@Param("keyword") String keyword,
                         @Param("location") String location,
                         @Param("jobType") JobType jobType,
                         @Param("experienceLevel") String experienceLevel,
                         @Param("salaryMin") Double salaryMin,
                         @Param("salaryMax") Double salaryMax,
                         Pageable pageable);

    long countByActiveTrue();

    @Query("SELECT DISTINCT j.location FROM Job j WHERE j.active = true ORDER BY j.location")
    List<String> findDistinctLocations();

    @Query("SELECT j.jobType, COUNT(j) FROM Job j GROUP BY j.jobType")
    List<Object[]> countJobsByType();

    @Query("SELECT COUNT(j) FROM Job j WHERE j.active = true AND (LOWER(j.title) LIKE LOWER(CONCAT('%', :category, '%')) OR LOWER(j.description) LIKE LOWER(CONCAT('%', :category, '%')))")
    long countByCategory(@Param("category") String category);

    @Query("SELECT j.employer, COUNT(j) as jobCount FROM Job j WHERE j.active = true GROUP BY j.employer ORDER BY jobCount DESC")
    List<Object[]> findTopEmployers(Pageable pageable);

    @Query("SELECT j FROM Job j WHERE j.active = true AND (" +
           "LOWER(j.skillsRequired) LIKE LOWER(CONCAT('%', :skill, '%')) OR " +
           "LOWER(j.title) LIKE LOWER(CONCAT('%', :skill, '%')) OR " +
           "LOWER(j.description) LIKE LOWER(CONCAT('%', :skill, '%'))) " +
           "ORDER BY j.postedAt DESC")
    List<Job> findRecommendedJobs(@Param("skill") String skill, Pageable pageable);
}
