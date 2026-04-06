package com.jobportal.jobportal.repository;

import com.jobportal.jobportal.model.Job;
import com.jobportal.jobportal.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {
    List<Job> findByActiveTrueOrderByPostedDateDesc();
    List<Job> findByTitleContainingIgnoreCaseOrCompanyContainingIgnoreCase(String title, String company);
    List<Job> findByPostedByOrderByPostedDateDesc(UserAccount postedBy);
    long countByActiveTrue();
}
