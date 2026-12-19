package com.example.ai_interview_Backend.dto;

import java.util.List;

public record ReportResponse(int overallScore, int correctAnswers, List<String> feedback) {}
