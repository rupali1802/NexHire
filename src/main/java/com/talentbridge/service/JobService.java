package com.talentbridge.service;

import com.talentbridge.dto.JobDTO;
import com.talentbridge.entity.Job;
import com.talentbridge.entity.User;
import com.talentbridge.enums.JobType;
import com.talentbridge.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
@Transactional
public class JobService {

    private final JobRepository jobRepository;
    private final com.talentbridge.repository.SavedJobRepository savedJobRepository;
    private final ActivityLogService activityLogService;

    public JobService(JobRepository jobRepository, com.talentbridge.repository.SavedJobRepository savedJobRepository, ActivityLogService activityLogService) {
        this.jobRepository = jobRepository;
        this.savedJobRepository = savedJobRepository;
        this.activityLogService = activityLogService;
    }

    public void saveJob(User user, Job job) {
        if (isJobSaved(user, job)) return;
        com.talentbridge.entity.SavedJob savedJob = new com.talentbridge.entity.SavedJob(user, job);
        savedJobRepository.save(savedJob);
    }

    public void unsaveJob(User user, Job job) {
        savedJobRepository.findByUserAndJob(user, job).ifPresent(savedJobRepository::delete);
    }

    public boolean isJobSaved(User user, Job job) {
        return savedJobRepository.findByUserAndJob(user, job).isPresent();
    }

    public List<com.talentbridge.entity.SavedJob> getSavedJobs(User user) {
        return savedJobRepository.findByUserOrderBySavedAtDesc(user);
    }

    public Job createJob(JobDTO dto, User employer) {
        Job job = new Job();
        job.setTitle(dto.getTitle());
        job.setDescription(dto.getDescription());
        job.setSkillsRequired(dto.getSkillsRequired());
        job.setLocation(dto.getLocation());
        job.setSalaryMin(dto.getSalaryMin());
        job.setSalaryMax(dto.getSalaryMax());
        job.setExperienceLevel(dto.getExperienceLevel());
        job.setJobType(dto.getJobType());
        job.setApplicationDeadline(dto.getApplicationDeadline());
        job.setUrgent(dto.isUrgent());
        job.setEmployer(employer);
        job.setActive(true);

        Job savedJob = jobRepository.save(job);

        activityLogService.log("JOB_POSTED",
                "New job posted: " + dto.getTitle(), employer);

        return savedJob;
    }

    public Job updateJob(Long jobId, JobDTO dto, User employer) {
        Job job = findById(jobId);

        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new RuntimeException("Unauthorized to edit this job");
        }

        job.setTitle(dto.getTitle());
        job.setDescription(dto.getDescription());
        job.setSkillsRequired(dto.getSkillsRequired());
        job.setLocation(dto.getLocation());
        job.setSalaryMin(dto.getSalaryMin());
        job.setSalaryMax(dto.getSalaryMax());
        job.setExperienceLevel(dto.getExperienceLevel());
        job.setJobType(dto.getJobType());
        job.setApplicationDeadline(dto.getApplicationDeadline());
        job.setUrgent(dto.isUrgent());

        activityLogService.log("JOB_UPDATED",
                "Job updated: " + dto.getTitle(), employer);

        return jobRepository.save(job);
    }

    public void deleteJob(Long jobId, User employer) {
        Job job = findById(jobId);

        if (!job.getEmployer().getId().equals(employer.getId())) {
            throw new RuntimeException("Unauthorized to delete this job");
        }

        activityLogService.log("JOB_DELETED",
                "Job deleted: " + job.getTitle(), employer);

        jobRepository.delete(job);
    }

    public void adminDeleteJob(Long jobId) {
        jobRepository.deleteById(jobId);
    }

    public Job findById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found"));
    }

    public Page<Job> findActiveJobs(Pageable pageable) {
        return jobRepository.findByActiveTrueOrderByPostedAtDesc(pageable);
    }

    public List<Job> findEmployerJobs(User employer) {
        return jobRepository.findByEmployerOrderByPostedAtDesc(employer);
    }

    public Page<Job> searchJobs(String keyword, String location, JobType jobType,
                                String experienceLevel, Double salaryMin, Double salaryMax, Pageable pageable) {
        return jobRepository.searchJobs(keyword, location, jobType, experienceLevel, salaryMin, salaryMax, pageable);
    }

    public long countActiveJobs() {
        return jobRepository.countByActiveTrue();
    }

    public long countAllJobs() {
        return jobRepository.count();
    }

    public List<String> getDistinctLocations() {
        return jobRepository.findDistinctLocations();
    }

    public List<Job> findAllJobs() {
        return jobRepository.findAll();
    }

    public List<Object[]> findTopEmployers(Pageable pageable) {
        return jobRepository.findTopEmployers(pageable);
    }

    public long countByCategory(String category) {
        return jobRepository.countByCategory(category);
    }

    public void toggleJobStatus(Long jobId) {
        Job job = findById(jobId);
        job.setActive(!job.isActive());
        jobRepository.save(job);
    }

    public JobDTO convertToDTO(Job job) {
        JobDTO dto = new JobDTO();
        dto.setId(job.getId());
        dto.setTitle(job.getTitle());
        dto.setDescription(job.getDescription());
        dto.setSkillsRequired(job.getSkillsRequired());
        dto.setLocation(job.getLocation());
        dto.setSalaryMin(job.getSalaryMin());
        dto.setSalaryMax(job.getSalaryMax());
        dto.setExperienceLevel(job.getExperienceLevel());
        dto.setJobType(job.getJobType());
        dto.setApplicationDeadline(job.getApplicationDeadline());
        dto.setUrgent(job.isUrgent());
        return dto;
    }

    public void incrementViewCount(Long jobId) {
        Job job = findById(jobId);
        job.setViewCount(job.getViewCount() + 1);
        jobRepository.save(job);
    }

    public List<Job> getJobsByIds(List<Long> ids) {
        return jobRepository.findAllById(ids);
    }

    public void save(Job job) {
        jobRepository.save(job);
    }

    public int calculateMatchScore(User student, Job job) {
        if (student == null) return 0;
        
        String comparisonText = "";
        if (student.getResumeContent() != null && !student.getResumeContent().isBlank()) {
            comparisonText = student.getResumeContent();
        } else if (student.getSkills() != null && !student.getSkills().isBlank()) {
            comparisonText = student.getSkills();
        }
        
        if (comparisonText.trim().isEmpty()) {
            // Demo Fallback for empty profiles
            return 35 + (int)(job.getId() % 30);
        }
        
        String comparisonLower = comparisonText.toLowerCase();
        String[] jobSkills = job.getSkillsRequired().toLowerCase().split("[,\\s]+");
        
        long matches = java.util.Arrays.stream(jobSkills)
                .map(String::trim)
                .filter(js -> !js.isEmpty())
                .filter(js -> comparisonLower.contains(js))
                .count();
                
        int score = (jobSkills.length > 0) ? (int) ((matches * 100.0) / jobSkills.length) : 0;
        
        // Bonus for job title overlap
        String jobTitleLower = job.getTitle().toLowerCase();
        for (String word : jobTitleLower.split("\\s+")) {
            if (word.length() > 3 && (comparisonLower.contains(word) || job.getSkillsRequired().toLowerCase().contains(word))) {
                score += 45;
                break;
            }
        }
        
        return Math.min(98, score);
    }

    public List<Job> getRecommendedJobs(User student, int limit) {
        String searchKeyword = "";
        
        // Priority 1: Use explicit skills from profile
        if (student.getSkills() != null && !student.getSkills().isBlank()) {
            String[] skills = student.getSkills().split("[,\\s]+");
            if (skills.length > 0) searchKeyword = skills[0].trim();
        }
        
        // Priority 2: If no profile skills, scan resume for technical keywords
        if (searchKeyword.isBlank() || searchKeyword.length() < 2) {
            if (student.getResumeContent() != null && !student.getResumeContent().isBlank()) {
                String content = student.getResumeContent().toLowerCase();
                String[] techKeywords = {"java", "python", "javascript", "react", "node", "sql", "spring", "aws", "docker", "flutter", "c++", "php", "angular", "vue", "ruby", "data", "analyst", "designer"};
                
                for (String kw : techKeywords) {
                    if (content.contains(kw)) {
                        searchKeyword = kw;
                        break;
                    }
                }
            }
        }
        
        // Priority 3: Fallback to latest jobs if no keyword found or no matches returned
        List<Job> recommendations = List.of();
        if (!searchKeyword.isBlank()) {
            recommendations = jobRepository.findRecommendedJobs(searchKeyword, org.springframework.data.domain.PageRequest.of(0, limit));
        }
        
        if (recommendations.isEmpty()) {
            return jobRepository.findByActiveTrueOrderByPostedAtDesc(org.springframework.data.domain.PageRequest.of(0, limit)).getContent();
        }
        
        return recommendations;
    }
}
