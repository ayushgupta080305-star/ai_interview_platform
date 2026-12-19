package com.example.ai_interview_Backend.controller;

import com.example.ai_interview_Backend.dto.*;
import com.example.ai_interview_Backend.service.InterviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
public class InterviewController {

    private final InterviewService interviewService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public StartInterviewResponse start(Authentication auth,
                                        @RequestParam("jobTitle") String jobTitle,
                                        @RequestParam("jobDescription") String jobDescription,
                                        @RequestParam("resume") MultipartFile resume) {
        return interviewService.start(auth.getName(), jobTitle, jobDescription, resume);
    }

    @PostMapping("/{id}/answer")
    public AnswerResponse answer(Authentication auth, @PathVariable Long id,
                                 @RequestBody AnswerRequest request) {
        return interviewService.answer(auth.getName(), id, request.answer());
    }

    @GetMapping("/{id}/report")
    public ReportResponse report(Authentication auth, @PathVariable Long id) {
        return interviewService.report(auth.getName(), id);
    }
}
