
package com.careerconnect.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.careerconnect.entity.Job;
import com.careerconnect.repository.JobRepository;

@Controller
public class AdminJobController {

    private final JobRepository jobRepository;

    public AdminJobController(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    @GetMapping("/admin/jobs")
    public String manageJobs(Model model) {
        model.addAttribute("jobs", jobRepository.findAll());
        return "manage-jobs";
    }

    @GetMapping("/admin/jobs/add")
    public String showAddJobForm(Model model) {
        model.addAttribute("job", new Job());
        return "add-job";
    }

    @PostMapping("/admin/jobs/save")
    public String saveJob(@ModelAttribute Job job) {
        jobRepository.save(job);
        return "redirect:/admin/jobs";
    }

    // Edit Job
    @GetMapping("/admin/jobs/edit/{id}")
    public String editJob(@PathVariable Long id, Model model) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Job ID"));

        model.addAttribute("job", job);

        return "edit-job";
    }

    // Update Job
    @PostMapping("/admin/jobs/update/{id}")
    public String updateJob(@PathVariable Long id,
                            @ModelAttribute Job updatedJob) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Job ID"));

        job.setTitle(updatedJob.getTitle());
        job.setCompany(updatedJob.getCompany());
        job.setLocation(updatedJob.getLocation());
        job.setJobType(updatedJob.getJobType());
        job.setSalary(updatedJob.getSalary());
        job.setDescription(updatedJob.getDescription());

        jobRepository.save(job);

        return "redirect:/admin/jobs";
    }
        
    // Delete Job
    @PostMapping("/admin/jobs/delete/{id}")
    public String deleteJob(@PathVariable Long id) {

        jobRepository.deleteById(id);

        return "redirect:/admin/jobs";
    }

}

