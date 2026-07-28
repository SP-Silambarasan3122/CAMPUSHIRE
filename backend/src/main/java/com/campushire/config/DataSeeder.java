package com.campushire.config;

import com.campushire.model.*;
import com.campushire.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Component
public class DataSeeder implements CommandLineRunner {
    private final UserRepository users;
    private final StudentProfileRepository students;
    private final CompanyProfileRepository companies;
    private final JobDriveRepository jobs;
    private final PasswordEncoder encoder;

    @Value("${app.seed-demo:true}") private boolean seedDemo;

    public DataSeeder(UserRepository users, StudentProfileRepository students,
                      CompanyProfileRepository companies, JobDriveRepository jobs,
                      PasswordEncoder encoder) {
        this.users = users; this.students = students; this.companies = companies;
        this.jobs = jobs; this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (seedDemo) {
            createAdmin();
            CompanyProfile company = createCompany();
            createStudent();
            createSampleJob(company);
        }
    }

    private void createAdmin() {
        if (users.existsByEmailIgnoreCase("admin@campushire.com")) return;
        User user = new User();
        user.setName("CampusHire Admin");
        user.setEmail("admin@campushire.com");
        user.setPassword(encoder.encode("Admin@123"));
        user.setRole(Role.ADMIN);
        users.save(user);
    }

    private CompanyProfile createCompany() {
        User user = users.findByEmailIgnoreCase("hr@techwave.com").orElseGet(() -> {
            User u = new User();
            u.setName("TechWave HR");
            u.setEmail("hr@techwave.com");
            u.setPassword(encoder.encode("Company@123"));
            u.setRole(Role.COMPANY);
            return users.save(u);
        });
        return companies.findByUser_Id(user.getId()).orElseGet(() -> {
            CompanyProfile p = new CompanyProfile();
            p.setUser(user);
            p.setCompanyName("TechWave Solutions");
            p.setWebsite("https://example.com");
            p.setDescription("Demo technology company hiring graduate software engineers.");
            return companies.save(p);
        });
    }

    private void createStudent() {
        User user = users.findByEmailIgnoreCase("student@campushire.com").orElseGet(() -> {
            User u = new User();
            u.setName("Demo Student");
            u.setEmail("student@campushire.com");
            u.setPassword(encoder.encode("Student@123"));
            u.setRole(Role.STUDENT);
            return users.save(u);
        });
        students.findByUser_Id(user.getId()).orElseGet(() -> {
            StudentProfile p = new StudentProfile();
            p.setUser(user);
            p.setRegisterNumber("312623104001");
            p.setDepartment("CSE");
            p.setCgpa(8.2);
            p.setGraduationYear(2027);
            p.setSkills("Java, React, SQL, Spring Boot");
            p.setPhone("9876543210");
            return students.save(p);
        });
    }

    private void createSampleJob(CompanyProfile company) {
        if (jobs.count() > 0) return;
        JobDrive job = new JobDrive();
        job.setCompany(company);
        job.setTitle("Graduate Software Engineer");
        job.setDescription("Build web applications with Java, Spring Boot, React and MySQL.");
        job.setLocation("Chennai");
        job.setEmploymentType("Full-time");
        job.setMinCgpa(7.0);
        job.setEligibleDepartments("CSE, IT, ECE");
        job.setRequiredSkills("Java, SQL, REST API, React");
        job.setDeadline(LocalDate.now().plusDays(30));
        job.setStatus(JobStatus.OPEN);
        jobs.save(job);
    }
}
