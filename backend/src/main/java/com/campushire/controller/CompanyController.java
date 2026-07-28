package com.campushire.controller;
import com.campushire.dto.AdminDtos.CompanyStats;
import com.campushire.dto.JobDtos.*;
import com.campushire.dto.ProfileDtos.*;
import com.campushire.service.CompanyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/company")
public class CompanyController {
    private final CompanyService service;
    public CompanyController(CompanyService service) { this.service = service; }

    @GetMapping("/profile") public CompanyProfileResponse profile() { return service.getProfile(); }
    @PutMapping("/profile") public CompanyProfileResponse updateProfile(
        @Valid @RequestBody CompanyProfileRequest request) {
        return service.updateProfile(request);
    }
    @PostMapping("/jobs")
    @ResponseStatus(HttpStatus.CREATED)
    public JobDriveResponse create(@Valid @RequestBody JobDriveRequest request) {
        return service.createJob(request);
    }
    @GetMapping("/jobs") public List<JobDriveResponse> jobs() { return service.getJobs(); }
    @PutMapping("/jobs/{id}") public JobDriveResponse update(
        @PathVariable Long id, @Valid @RequestBody JobDriveRequest request) {
        return service.updateJob(id, request);
    }
    @PatchMapping("/jobs/{id}/status") public JobDriveResponse status(
        @PathVariable Long id, @Valid @RequestBody JobStatusRequest request) {
        return service.updateStatus(id, request);
    }
    @GetMapping("/jobs/{id}/applications")
    public List<ApplicationResponse> applications(@PathVariable Long id) {
        return service.getApplications(id);
    }
    @PatchMapping("/applications/{id}/status")
    public ApplicationResponse applicationStatus(
        @PathVariable Long id, @Valid @RequestBody ApplicationStatusRequest request) {
        return service.updateApplication(id, request);
    }
    @GetMapping("/stats") public CompanyStats stats() { return service.getStats(); }
}
