package com.careerconnect.service;

import com.careerconnect.entity.JobApplication;
import com.careerconnect.repository.JobApplicationRepository;
import org.springframework.stereotype.Service;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;

    public JobApplicationService(JobApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public JobApplication saveApplication(JobApplication application) {
        return applicationRepository.save(application);
    }
}
