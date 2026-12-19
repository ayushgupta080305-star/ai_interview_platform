# AI Interview Preparation Platform - Backend

Spring Boot 3, Spring Security + JWT, Spring Data JPA, MySQL, Apache PDFBox, OpenAI-compatible LLM API.

## Run
1. Install Java 17 and MySQL, then run: CREATE DATABASE ai_interview;
2. Set YOUR_MYSQL_PASSWORD in src/main/resources/application.properties
3. Set the environment variable DEEPSEEK_API_KEY (Groq or DeepSeek key)
4. mvn spring-boot:run

## API
| Method | URL | Purpose |
|---|---|---|
| POST | /api/auth/register | Register, returns JWT |
| POST | /api/auth/login | Login, returns JWT |
| POST | /api/interviews | Start (form-data: jobTitle, jobDescription, resume PDF) |
| POST | /api/interviews/{id}/answer | Send answer {"answer": "..."}, get next question |
| GET | /api/interviews/{id}/report | Score, correct answers, feedback |

Send the token as: Authorization: Bearer <token>
