package com.campushire.repository;
import com.campushire.model.JobDrive;
import com.campushire.model.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface JobDriveRepository extends JpaRepository<JobDrive, Long> {
    List<JobDrive> findByStatusOrderByCreatedAtDesc(JobStatus status);
    List<JobDrive> findByCompany_IdOrderByCreatedAtDesc(Long companyId);
    List<JobDrive> findAllByOrderByCreatedAtDesc();
    long countByCompany_Id(Long companyId);
    long countByCompany_IdAndStatus(Long companyId, JobStatus status);
}
