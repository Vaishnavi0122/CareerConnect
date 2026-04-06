package com.jobportal.jobportal.repository;

import com.jobportal.jobportal.model.ApplicationStatus;
import com.jobportal.jobportal.model.JobApplication;
import com.jobportal.jobportal.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<JobApplication, Long> {
    List<JobApplication> findAllByOrderByApplicationDateDesc();
    List<JobApplication> findByJob_PostedByOrderByApplicationDateDesc(UserAccount employer);
    List<JobApplication> findByApplicantOrderByApplicationDateDesc(UserAccount applicant);
    long countByApplicant(UserAccount applicant);
    long countByApplicantAndStatus(UserAccount applicant, ApplicationStatus status);
    long countByJob_PostedBy(UserAccount employer);
    long countByJob_PostedByAndStatus(UserAccount employer, ApplicationStatus status);
    long countByStatus(ApplicationStatus status);
}
