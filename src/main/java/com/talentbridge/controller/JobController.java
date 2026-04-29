package com.talentbridge.controller;

import com.talentbridge.entity.Job;
import com.talentbridge.enums.JobType;
import com.talentbridge.service.JobService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public String browseJobs(@RequestParam(required = false) String keyword,
                             @RequestParam(required = false) String location,
                             @RequestParam(required = false) JobType jobType,
                             @RequestParam(required = false) String experienceLevel,
                             @RequestParam(required = false) Double salaryMin,
                             @RequestParam(required = false) Double salaryMax,
                             Model model) {
        Page<Job> jobPage;
        boolean hasFilters = keyword != null || location != null || jobType != null
                || experienceLevel != null || salaryMin != null || salaryMax != null;

        if (hasFilters) {
            jobPage = jobService.searchJobs(keyword, location, jobType, experienceLevel, salaryMin, salaryMax, PageRequest.of(0, 100));
        } else {
            jobPage = jobService.findActiveJobs(PageRequest.of(0, 100));
        }

        List<Map<String, Object>> jobListWithScore = jobPage.getContent().stream().map(job -> {
            Map<String, Object> map = new HashMap<>();
            map.put("job", job);
            map.put("matchScore", 0);
            return map;
        }).toList();

        model.addAttribute("jobsWithScore", jobListWithScore);
        model.addAttribute("jobPage", jobPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("location", location);
        model.addAttribute("jobType", jobType);
        model.addAttribute("experienceLevel", experienceLevel);
        model.addAttribute("salaryMin", salaryMin);
        model.addAttribute("salaryMax", salaryMax);
        model.addAttribute("jobTypes", JobType.values());
        model.addAttribute("locations", jobService.getDistinctLocations());
        model.addAttribute("totalResults", jobPage.getTotalElements());

        return "student/browse-jobs";
    }

    @GetMapping("/{id}")
    public String jobDetail(@PathVariable Long id, Model model, HttpSession session) {
        Job job = jobService.findById(id);
        
        // Feature 3: Increment view count
        jobService.incrementViewCount(id);

        // Feature 7: Recently Viewed Jobs
        LinkedList<Long> recentlyViewed = (LinkedList<Long>) session.getAttribute("recentlyViewed");
        if (recentlyViewed == null) {
            recentlyViewed = new LinkedList<>();
        }
        recentlyViewed.remove(id); // Remove if already exists to move to front
        recentlyViewed.addFirst(id);
        if (recentlyViewed.size() > 5) {
            recentlyViewed.removeLast();
        }
        session.setAttribute("recentlyViewed", recentlyViewed);

        model.addAttribute("job", job);
        return "student/job-detail";
    }
}
