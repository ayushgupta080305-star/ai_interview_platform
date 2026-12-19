package com.example.ai_interview_Backend.controller;

import com.example.ai_interview_Backend.service.DeepSeekService;
import com.example.ai_interview_Backend.service.ResumeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/** Temporary endpoints for Postman testing. Delete before final release. */
@RestController
@RequiredArgsConstructor
public class TestController {

    private final ResumeService resumeService;
    private final DeepSeekService deepSeekService;

    @GetMapping("/api/test/ai")
    public String ai() {
        try {
            return deepSeekService.chat(List.of(
                    Map.of("role", "user", "content", "Say hello in one line.")));
        } catch (Exception e) {
            return "ERROR: " + e.getMessage();
        }
    }

    @GetMapping("/api/hello")
    public String hello(Authentication authentication) {
        return "Hello " + authentication.getName();
    }

    @PostMapping("/api/test/resume")
    public String resume(@RequestParam("resume") MultipartFile file) {
        return resumeService.extractText(file);
    }
}
