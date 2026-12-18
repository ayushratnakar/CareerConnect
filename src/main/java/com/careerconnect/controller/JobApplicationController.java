package com.careerconnect.controller;

import com.careerconnect.entity.JobApplication;
import com.careerconnect.service.JobApplicationService;
import com.careerconnect.service.JobService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Controller
public class JobApplicationController {

    private final JobApplicationService applicationService;
    private final JobService jobService;

    public JobApplicationController(
            JobApplicationService applicationService,
            JobService jobService) {
        this.applicationService = applicationService;
        this.jobService = jobService;
    }

    @GetMapping("/jobs/{jobId}/apply")
    public String showApplicationForm(
            @PathVariable Long jobId, Model model) {

        return jobService.getJobById(jobId)
                .map(job -> {
                    model.addAttribute("job", job);
                    model.addAttribute("application", new JobApplication());
                    return "application-form";
                })
                .orElse("redirect:/");
    }

    @PostMapping("/jobs/{jobId}/apply")
    public String submitApplication(
            @PathVariable Long jobId,
            @ModelAttribute JobApplication application,
            @RequestParam("resume") MultipartFile resume,
            RedirectAttributes redirectAttributes) {

        return jobService.getJobById(jobId)
                .map(job -> {
                    try {
                        if (resume.isEmpty()
                                || resume.getOriginalFilename() == null
                                || !resume.getOriginalFilename()
                                    .toLowerCase().endsWith(".pdf")
                                || !"application/pdf".equalsIgnoreCase(
                                    resume.getContentType())) {

                            redirectAttributes.addFlashAttribute(
                                    "errorMessage",
                                    "Please upload a valid PDF resume.");
                            return "redirect:/jobs/" + jobId + "/apply";
                        }

                        Path uploadPath = Paths.get("uploads", "resumes")
                                .toAbsolutePath().normalize();

                        Files.createDirectories(uploadPath);

                        String fileName = UUID.randomUUID() + ".pdf";

                        Path filePath = uploadPath.resolve(fileName);

                        Files.copy(resume.getInputStream(), filePath);

                        application.setResumeFileName(fileName);
                        application.setJob(job);

                        applicationService.saveApplication(application);

                        redirectAttributes.addFlashAttribute(
                                "successMessage",
                                "Your application has been submitted successfully!");

                        return "redirect:/jobs/" + jobId;

                    } catch (IOException e) {
                        redirectAttributes.addFlashAttribute(
                                "errorMessage",
                                "Resume upload failed. Please try again.");
                        return "redirect:/jobs/" + jobId + "/apply";
                    }
                })
                .orElse("redirect:/");
    }
}
