package com.example.ai_interview_Backend.repository;

import com.example.ai_interview_Backend.entity.Message;
import com.example.ai_interview_Backend.entity.MessageRole;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {
    List<Message> findByInterviewIdOrderByIdAsc(Long interviewId);
    long countByInterviewIdAndRole(Long interviewId, MessageRole role);
}
