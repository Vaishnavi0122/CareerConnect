package com.jobportal.jobportal.config;

import com.jobportal.jobportal.repository.ApplicationRepository;
import com.jobportal.jobportal.repository.JobRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initializeEmptyState(JobRepository jobRepository,
                                           ApplicationRepository applicationRepository) {
        return args -> {
            applicationRepository.deleteAll();
            jobRepository.deleteAll();
        };
    }
}
