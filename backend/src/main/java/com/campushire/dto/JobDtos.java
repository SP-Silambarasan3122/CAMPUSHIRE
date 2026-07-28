package com.campushire.dto;
import com.campushire.model.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
public final class JobDtos {
    private JobDtos() {}
    public record JobDriveRequest(
        @NotBlank String title,
        @NotBlank String description,
        @NotBlank String location,
        @NotBlank String employmentType,
        @NotNull @DecimalMin("0.0") @DecimalMax("10.0") Double minCgpa,
        String eligibleDepartments,
        String requiredSkills,
        @NotNull @FutureOrPresent LocalDate deadline
    ) {}
    public record JobStatusRequest(@NotNull JobStatus status) {}
    public record JobDriveResponse(
        Long id, Long companyId, String companyName, String title,
        String description, String location, String employmentType,
        Double minCgpa, String eligibleDepartments, String requiredSkills,
        LocalDate deadline, JobStatus status, LocalDateTime createdAt,
        boolean eligible, boolean applied
    ) {}
    public record ApplicationStatusRequest(@NotNull ApplicationStatus status, String remarks) {}
    public record ApplicationResponse(
        Long id, Long jobId, String jobTitle, String companyName,
        Long studentId, String studentName, String studentEmail,
        String registerNumber, String department, Double cgpa,
        ApplicationStatus status, String remarks, LocalDateTime appliedAt
    ) {}
}
