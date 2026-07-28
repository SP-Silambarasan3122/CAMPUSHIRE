package com.campushire.repository;
import com.campushire.model.CompanyProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface CompanyProfileRepository extends JpaRepository<CompanyProfile, Long> {
    Optional<CompanyProfile> findByUser_Id(Long userId);
}
