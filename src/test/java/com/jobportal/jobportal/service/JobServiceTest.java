package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.JobRequest;
import com.jobportal.jobportal.dto.JobResponse;
import com.jobportal.jobportal.model.Job;
import com.jobportal.jobportal.model.JobType;
import com.jobportal.jobportal.model.UserAccount;
import com.jobportal.jobportal.model.UserRole;
import com.jobportal.jobportal.repository.JobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @InjectMocks
    private JobService jobService;

    @Test
    void createJobUsesEmployerCompanyEnumJobTypeAndBigDecimalSalary() {
        UserAccount employer = new UserAccount();
        employer.setId(7L);
        employer.setRole(UserRole.EMPLOYER);
        employer.setCompanyName("JPMC");

        JobRequest request = new JobRequest(
                "Software Engineer",
                "Hyderabad",
                JobType.FULL_TIME,
                "Backend developer role",
                new BigDecimal("1200000"),
                "2+ years",
                true
        );

        when(jobRepository.save(any(Job.class))).thenAnswer(invocation -> {
            Job savedJob = invocation.getArgument(0, Job.class);
            savedJob.setId(11L);
            return savedJob;
        });

        JobResponse response = jobService.createJob(request, employer);

        ArgumentCaptor<Job> jobCaptor = ArgumentCaptor.forClass(Job.class);
        verify(jobRepository).save(jobCaptor.capture());

        Job savedJob = jobCaptor.getValue();
        assertThat(savedJob.getCompany()).isEqualTo("JPMC");
        assertThat(savedJob.getJobType()).isEqualTo(JobType.FULL_TIME);
        assertThat(savedJob.getSalary()).isEqualByComparingTo("1200000");
        assertThat(savedJob.getPostedBy()).isSameAs(employer);
        assertThat(response.company()).isEqualTo("JPMC");
        assertThat(response.jobType()).isEqualTo(JobType.FULL_TIME);
        assertThat(response.salary()).isEqualByComparingTo("1200000");
    }

    @Test
    void createJobDefaultsToActiveWhenFieldIsOmitted() {
        UserAccount employer = new UserAccount();
        employer.setId(7L);
        employer.setRole(UserRole.EMPLOYER);
        employer.setCompanyName("JPMC");

        JobRequest request = new JobRequest(
                "Platform Engineer",
                "Hyderabad",
                JobType.FULL_TIME,
                "Platform engineering role",
                new BigDecimal("900000"),
                "3+ years",
                null
        );

        when(jobRepository.save(any(Job.class))).thenAnswer(invocation -> invocation.getArgument(0, Job.class));

        JobResponse response = jobService.createJob(request, employer);

        assertThat(response.active()).isTrue();
    }
}
