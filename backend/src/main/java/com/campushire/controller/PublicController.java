package com.campushire.controller;
import com.campushire.dto.JobDtos.JobDriveResponse;
import com.campushire.model.JobStatus;
import com.campushire.repository.JobDriveRepository;
import com.campushire.service.JobViewMapper;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@RestController
@RequestMapping("/api/public")
public class PublicController {
    private final JobDriveRepository jobs;
    private final JobViewMapper mapper;
    public PublicController(JobDriveRepository jobs, JobViewMapper mapper) {
        this.jobs = jobs; this.mapper = mapper;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "CampusHire API");
    }

    @GetMapping("/jobs")
    @Transactional(readOnly = true)
    public List<JobDriveResponse> jobs() {
        return jobs.findByStatusOrderByCreatedAtDesc(JobStatus.OPEN)
            .stream().map(job -> mapper.job(job, false, false)).toList();
    }
}
