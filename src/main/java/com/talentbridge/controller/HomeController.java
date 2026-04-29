package com.talentbridge.controller;

import com.talentbridge.entity.Job;
import com.talentbridge.service.JobService;
import com.talentbridge.service.ApplicationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.data.domain.PageRequest;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Arrays;

@Controller
public class HomeController {

    private final JobService jobService;
    private final com.talentbridge.service.UserService userService;
    private final ApplicationService applicationService;

    public HomeController(JobService jobService, com.talentbridge.service.UserService userService, ApplicationService applicationService) {
        this.jobService = jobService;
        this.userService = userService;
        this.applicationService = applicationService;
    }

    @GetMapping({"/", "/home"})
    public String homePage(Model model) {
        // Ticker Jobs (10 newest)
        List<Job> latestJobs = jobService.findActiveJobs(PageRequest.of(0, 10)).getContent();
        model.addAttribute("latestJobs", latestJobs);

        // Featured Jobs (6 newest)
        List<Job> featuredJobs = latestJobs.size() > 6 ? latestJobs.subList(0, 6) : latestJobs;
        model.addAttribute("featuredJobs", featuredJobs);

        // Top Employers (6 by active job count)
        List<Object[]> topEmployersObj = jobService.findTopEmployers(PageRequest.of(0, 6));
        model.addAttribute("topEmployersObj", topEmployersObj);

        // Live Platform Stats
        model.addAttribute("totalJobs", jobService.countActiveJobs());
        model.addAttribute("totalCompanies", userService.countByRole(com.talentbridge.enums.Role.EMPLOYER));
        model.addAttribute("totalStudents", userService.countByRole(com.talentbridge.enums.Role.STUDENT));
        model.addAttribute("hiredCount", applicationService.countByStatus(com.talentbridge.enums.ApplicationStatus.SHORTLISTED));

        // Category Counts
        List<String> categories = Arrays.asList("Technology", "Design", "Finance", "Healthcare", "Marketing", "Education", "Engineering", "Mobile Dev");
        Map<String, Long> categoryCounts = new HashMap<>();
        for (String cat : categories) {
            categoryCounts.put(cat, jobService.countByCategory(cat));
        }
        model.addAttribute("categoryCounts", categoryCounts);

        return "home";
    }
}
