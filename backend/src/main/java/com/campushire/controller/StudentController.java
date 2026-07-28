package com.campushire.controller;
import com.campushire.dto.AdminDtos.StudentStats;
import com.campushire.dto.JobDtos.*;
import com.campushire.dto.ProfileDtos.*;
import com.campushire.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {
    private final StudentService service;
    public StudentController(StudentService service) { this.service = service; }

    @GetMapping("/profile") public StudentProfileResponse profile() { return service.getProfile(); }
    @PutMapping("/profile") public StudentProfileResponse update(
        @Valid @RequestBody StudentProfileRequest request) {
        return service.updateProfile(request);
    }
    @GetMapping("/jobs") public List<JobDriveResponse> jobs() { return service.getOpenJobs(); }
    @PostMapping("/jobs/{jobId}/apply")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse apply(@PathVariable Long jobId) { return service.apply(jobId); }
    @GetMapping("/applications")
    public List<ApplicationResponse> applications() { return service.getApplications(); }
    @GetMapping("/stats") public StudentStats stats() { return service.getStats(); }
}
