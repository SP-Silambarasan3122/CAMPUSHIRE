package com.campushire.dto;
import jakarta.validation.constraints.*;
public final class ProfileDtos {
    private ProfileDtos() {}
    public record StudentProfileRequest(
        String registerNumber,
        String department,
        @DecimalMin("0.0") @DecimalMax("10.0") Double cgpa,
        @Min(2020) @Max(2100) Integer graduationYear,
        String skills,
        String phone,
        String resumeUrl
    ) {}
    public record StudentProfileResponse(
        Long id, String name, String email, String registerNumber,
        String department, Double cgpa, Integer graduationYear,
        String skills, String phone, String resumeUrl
    ) {}
    public record CompanyProfileRequest(
        @NotBlank String companyName, String website, String description
    ) {}
    public record CompanyProfileResponse(
        Long id, String ownerName, String email, String companyName,
        String website, String description
    ) {}
}
