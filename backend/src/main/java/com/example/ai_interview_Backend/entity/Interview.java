package com.example.ai_interview_Backend.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "interviews")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Interview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private String jobTitle;

    @Column(columnDefinition = "TEXT")
    private String jobDescription;

    @Column(columnDefinition = "TEXT")
    private String resumeText;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private InterviewStatus status = InterviewStatus.IN_PROGRESS;

    private Integer overallScore;     // 0-100, filled at the end
    private Integer correctAnswers;   // filled at the end

    @Column(columnDefinition = "TEXT")
    private String feedback;          // JSON array of feedback points

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
