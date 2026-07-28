package com.campushire.controller;
import com.campushire.dto.AdminDtos.*;
import com.campushire.dto.JobDtos.JobDriveResponse;
import com.campushire.service.AdminService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService service;
    public AdminController(AdminService service) { this.service = service; }
    @GetMapping("/stats") public AdminStats stats() { return service.stats(); }
    @GetMapping("/users") public List<UserSummary> users() { return service.users(); }
    @GetMapping("/jobs") public List<JobDriveResponse> jobs() { return service.jobs(); }
}
