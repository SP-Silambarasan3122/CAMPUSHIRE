package com.campushire.repository;
import com.campushire.model.ApplicationStatus;
import com.campushire.model.JobApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {
    boolean existsByJobDrive_IdAndStudent_Id(Long jobDriveId, Long studentId);
    List<JobApplication> findByStudent_IdOrderByAppliedAtDesc(Long studentId);
    List<JobApplication> findByJobDrive_IdOrderByAppliedAtDesc(Long jobDriveId);
    long countByStudent_Id(Long studentId);
    long countByStudent_IdAndStatus(Long studentId, ApplicationStatus status);
    long countByJobDrive_Company_Id(Long companyId);
    long countByJobDrive_Company_IdAndStatus(Long companyId, ApplicationStatus status);
    long countByStatus(ApplicationStatus status);
}
