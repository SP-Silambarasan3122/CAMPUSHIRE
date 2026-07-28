package com.campushire.dto;
import com.campushire.model.Role;
import java.time.LocalDateTime;
public final class AdminDtos {
    private AdminDtos() {}
    public record UserSummary(
        Long id, String name, String email, Role role,
        boolean enabled, LocalDateTime createdAt
    ) {}
    public record AdminStats(
        long totalUsers, long students, long companies,
        long totalJobs, long openJobs, long totalApplications,
        long selectedStudents
    ) {}
    public record CompanyStats(
        long totalJobs, long openJobs, long totalApplications,
        long shortlisted, long selected
    ) {}
    public record StudentStats(
        long totalApplications, long shortlisted, long interviews, long selected
    ) {}
}
