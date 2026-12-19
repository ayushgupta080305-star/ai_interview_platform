package com.example.ai_interview_Backend.service;

import com.example.ai_interview_Backend.dto.AnswerResponse;
import com.example.ai_interview_Backend.dto.ReportResponse;
import com.example.ai_interview_Backend.dto.StartInterviewResponse;
import com.example.ai_interview_Backend.entity.*;
import com.example.ai_interview_Backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private static final int TOTAL_QUESTIONS = 5;

    private final UserRepository userRepository;
    private final InterviewRepository interviewRepository;
    private final MessageRepository messageRepository;
    private final ResumeService resumeService;
    private final DeepSeekService deepSeekService;

    public StartInterviewResponse start(String email, String jobTitle,
                                        String jobDescription, MultipartFile resume) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

        Interview interview = new Interview();
        interview.setUser(user);
        interview.setJobTitle(jobTitle);
        interview.setJobDescription(jobDescription);
        interview.setResumeText(resumeService.extractText(resume));
        interview = interviewRepository.save(interview);

        String question = nextQuestion(interview);
        return new StartInterviewResponse(interview.getId(), question);
    }

    public AnswerResponse answer(String email, Long id, String answer) {
        Interview interview = getOwned(email, id);
        if (interview.getStatus() == InterviewStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Interview already completed");
        }
        saveMessage(interview, MessageRole.USER, answer);

        long asked = messageRepository.countByInterviewIdAndRole(id, MessageRole.AI);
        if (asked >= TOTAL_QUESTIONS) {
            interview.setStatus(InterviewStatus.COMPLETED);
            interviewRepository.save(interview);
            return new AnswerResponse("Thank you. The interview is complete.", true);
        }
        return new AnswerResponse(nextQuestion(interview), false);
    }

    public ReportResponse report(String email, Long id) {
        Interview interview = getOwned(email, id);
        if (interview.getStatus() != InterviewStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Interview is not finished yet");
        }
        if (interview.getOverallScore() != null) {
            return new ReportResponse(interview.getOverallScore(), interview.getCorrectAnswers(),
                    Arrays.asList(interview.getFeedback().split("\n")));
        }

        StringBuilder transcript = new StringBuilder();
        for (Message m : messageRepository.findByInterviewIdOrderByIdAsc(id)) {
            transcript.append(m.getRole() == MessageRole.AI ? "Interviewer: " : "Candidate: ")
                      .append(m.getContent()).append("\n");
        }

        List<Map<String, String>> msgs = List.of(
                Map.of("role", "system", "content", "You are a strict but fair interview evaluator."),
                Map.of("role", "user", "content",
                        "Role: " + interview.getJobTitle() + "\n\nInterview transcript:\n" + transcript
                        + "\nEvaluate the candidate. Reply in exactly this format and nothing else:\n"
                        + "SCORE: <number 0-100>\n"
                        + "CORRECT: <number of questions answered correctly, 0-" + TOTAL_QUESTIONS + ">\n"
                        + "FEEDBACK:\n- <improvement point>\n(give 4 to 5 feedback points, one per line starting with -)"));

        String reply = deepSeekService.chat(msgs);

        int score = 0, correct = 0;
        List<String> feedback = new ArrayList<>();
        for (String line : reply.split("\n")) {
            String l = line.trim();
            if (l.toUpperCase().startsWith("SCORE:")) score = firstNumber(l);
            else if (l.toUpperCase().startsWith("CORRECT:")) correct = firstNumber(l);
            else if (l.startsWith("-")) feedback.add(l.substring(1).trim());
        }
        if (feedback.isEmpty()) feedback.add("No detailed feedback available.");

        interview.setOverallScore(score);
        interview.setCorrectAnswers(correct);
        interview.setFeedback(String.join("\n", feedback));
        interviewRepository.save(interview);

        return new ReportResponse(score, correct, feedback);
    }

    private String nextQuestion(Interview interview) {
        List<Map<String, String>> msgs = new ArrayList<>();
        msgs.add(Map.of("role", "system", "content", systemPrompt(interview)));
        for (Message m : messageRepository.findByInterviewIdOrderByIdAsc(interview.getId())) {
            msgs.add(Map.of("role", m.getRole() == MessageRole.AI ? "assistant" : "user",
                            "content", m.getContent()));
        }
        if (msgs.size() == 1) {
            msgs.add(Map.of("role", "user", "content", "Start the interview. Ask the first question."));
        }
        String question = deepSeekService.chat(msgs);
        saveMessage(interview, MessageRole.AI, question);
        return question;
    }

    private String systemPrompt(Interview i) {
        return "You are a professional interviewer hiring for the role of " + i.getJobTitle() + ". "
                + "Job description: " + i.getJobDescription() + ". "
                + "Candidate resume: " + i.getResumeText() + ". "
                + "Ask ONE interview question at a time, based on the resume and job description. "
                + "Keep each question short (max 2 sentences) because it will be spoken aloud. "
                + "Do not give answers or feedback during the interview. Reply with only the question.";
    }

    private Interview getOwned(String email, Long id) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        return interviewRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Interview not found"));
    }

    private void saveMessage(Interview interview, MessageRole role, String content) {
        Message m = new Message();
        m.setInterview(interview);
        m.setRole(role);
        m.setContent(content);
        messageRepository.save(m);
    }

    private int firstNumber(String s) {
        Matcher m = Pattern.compile("\\d+").matcher(s.substring(s.indexOf(':') + 1));
        return m.find() ? Integer.parseInt(m.group()) : 0;
    }
}
