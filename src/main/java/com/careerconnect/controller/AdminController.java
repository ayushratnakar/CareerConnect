
package com.careerconnect.controller;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

import com.careerconnect.entity.JobApplication;
import com.careerconnect.repository.JobApplicationRepository;

@Controller
public class AdminController {

    private final JobApplicationRepository applicationRepository;

    public AdminController(JobApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    @GetMapping("/admin")
    public String adminDashboard(Model model) {

        model.addAttribute("applications",
                applicationRepository.findAll());

        model.addAttribute("totalApplications",
                applicationRepository.count());

        return "admin-dashboard";
    }

    @PostMapping("/admin/delete/{id}")
    public String deleteApplication(@PathVariable Long id) {

        applicationRepository.deleteById(id);

        return "redirect:/admin";
    }

    @GetMapping("/admin/resume/{id}")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long id) {

        JobApplication application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Application not found"));

        String fileName = application.getResumeFileName();

        if (fileName == null || fileName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Resume not available");
        }

        Path uploadDirectory = Paths.get("uploads", "resumes")
                .toAbsolutePath().normalize();

        Path filePath = uploadDirectory.resolve(fileName).normalize();

        if (!filePath.startsWith(uploadDirectory)
                || !Files.isRegularFile(filePath)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Resume file not found");
        }

        Resource resource = new FileSystemResource(filePath);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"resume.pdf\"")
                .body(resource);
    }
}
