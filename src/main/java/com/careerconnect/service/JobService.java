
package com.careerconnect.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.careerconnect.entity.Job;
import com.careerconnect.repository.JobRepository;

@Service
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    public Job saveJob(Job job) {
        return jobRepository.save(job);
    }

    public List<Job> searchJobs(String keyword) {
        return jobRepository.findByTitleContainingIgnoreCaseOrCompanyContainingIgnoreCase(
            keyword, keyword
        );
        
    }
      public Optional<Job> getJobById(Long id) {
      return jobRepository.findById(id);
  }

}
