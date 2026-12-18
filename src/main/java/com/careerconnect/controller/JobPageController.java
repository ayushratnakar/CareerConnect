
package com.careerconnect.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.careerconnect.service.JobService;

@Controller
public class JobPageController {

    private final JobService jobService;

    public JobPageController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping("/jobs/{id}")
    public String jobDetails(@PathVariable Long id, Model model) {

        return jobService.getJobById(id)
                .map(job -> {
                    model.addAttribute("job", job);
                    return "job-details";
                })
                .orElse("redirect:/");
    }
}

