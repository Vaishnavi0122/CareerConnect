package com.jobportal.jobportal.service;

import com.jobportal.jobportal.dto.JobRequest;
import com.jobportal.jobportal.dto.JobResponse;
import com.jobportal.jobportal.model.Job;
import com.jobportal.jobportal.model.UserAccount;
import com.jobportal.jobportal.model.UserRole;
import com.jobportal.jobportal.repository.JobRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public List<JobResponse> getAllJobs(String search, UserAccount user) {
        List<Job> jobs;
        if (user.getRole() == UserRole.EMPLOYER) {
            jobs = jobRepository.findByPostedByOrderByPostedDateDesc(user);
        } else {
            jobs = (search == null || search.isBlank())
                    ? jobRepository.findByActiveTrueOrderByPostedDateDesc()
                    : jobRepository.findByTitleContainingIgnoreCaseOrCompanyContainingIgnoreCase(search, search)
                    .stream()
                    .filter(Job::isActive)
                    .toList();
        }

        return jobs.stream()
                .sorted((first, second) -> second.getPostedDate().compareTo(first.getPostedDate()))
                .map(this::toResponse)
                .toList();
    }

    public List<JobResponse> getActiveJobs() {
        return jobRepository.findByActiveTrueOrderByPostedDateDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    public JobResponse getJobById(Long id, UserAccount user) {
        Job job = findJobEntity(id);
        if (user.getRole() == UserRole.EMPLOYER) {
            verifyOwnership(job, user);
        } else if (!job.isActive()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found");
        }
        return toResponse(job);
    }

    public JobResponse createJob(JobRequest request, UserAccount employer) {
        Job job = new Job();
        job.setTitle(request.title());
        job.setCompany(employer.getCompanyName());
        job.setLocation(request.location());
        job.setJobType(request.jobType());
        job.setDescription(request.description());
        job.setSalary(request.salary());
        job.setExperienceLevel(request.experienceLevel());
        job.setActive(resolveActiveFlag(request));
        job.setPostedDate(LocalDate.now());
        job.setPostedBy(employer);
        return toResponse(jobRepository.save(job));
    }

    public Job findJobEntity(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found"));
    }

    public JobResponse updateJob(Long id, JobRequest request, UserAccount employer) {
        Job job = findJobEntity(id);
        verifyOwnership(job, employer);
        job.setTitle(request.title());
        job.setCompany(employer.getCompanyName());
        job.setLocation(request.location());
        job.setJobType(request.jobType());
        job.setDescription(request.description());
        job.setSalary(request.salary());
        job.setExperienceLevel(request.experienceLevel());
        job.setActive(resolveActiveFlag(request));
        return toResponse(jobRepository.save(job));
    }

    public void deleteJob(Long id, UserAccount employer) {
        Job job = findJobEntity(id);
        verifyOwnership(job, employer);
        jobRepository.delete(job);
    }

    public long countAllJobs() {
        return jobRepository.count();
    }

    public long countActiveJobs() {
        return jobRepository.countByActiveTrue();
    }

    private void verifyOwnership(Job job, UserAccount employer) {
        if (!job.getPostedBy().getId().equals(employer.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only manage your own job posts");
        }
    }

    private boolean resolveActiveFlag(JobRequest request) {
        return request.active() == null || request.active();
    }

    private JobResponse toResponse(Job job) {
        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getCompany(),
                job.getLocation(),
                job.getJobType(),
                job.getDescription(),
                job.getSalary(),
                job.getExperienceLevel(),
                job.getPostedDate(),
                job.isActive()
        );
    }
}
