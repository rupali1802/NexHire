package com.talentbridge.controller;

import com.talentbridge.repository.ApplicationRepository;
import com.talentbridge.repository.JobRepository;
import com.talentbridge.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/api/stats")
public class AdminApiController {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;

    public AdminApiController(UserRepository userRepository, JobRepository jobRepository, ApplicationRepository applicationRepository) {
        this.userRepository = userRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
    }

    @GetMapping("/weekly-registrations")
    public Map<String, Object> getWeeklyRegistrations() {
        Map<String, Object> response = new HashMap<>();
        response.put("data", userRepository.countRegistrationsPerWeek().stream()
                .map(row -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("year", row[0]);
                    map.put("week", row[1]);
                    map.put("count", row[2]);
                    map.put("label", "W" + row[1] + " " + row[0]);
                    return map;
                }).collect(Collectors.toList()));
        return response;
    }

    @GetMapping("/daily-applications")
    public Map<String, Object> getDailyApplications() {
        Map<String, Object> response = new HashMap<>();
        response.put("data", applicationRepository.countApplicationsPerDay().stream()
                .map(row -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("date", row[0].toString());
                    map.put("count", row[1]);
                    return map;
                }).collect(Collectors.toList()));
        return response;
    }

    @GetMapping("/jobs-by-type")
    public Map<String, Object> getJobsByType() {
        Map<String, Object> response = new HashMap<>();
        response.put("data", jobRepository.countJobsByType().stream()
                .map(row -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("type", row[0].toString());
                    map.put("count", row[1]);
                    return map;
                }).collect(Collectors.toList()));
        return response;
    }
}
