# AI Interview Preparation Platform

Full-stack mock interview app. Upload your resume, enter a job title and description, and an AI interviewer asks you questions by voice. You answer by voice and get a scored report at the end.

## Tech stack
- **Frontend:** React 18, Vite, Tailwind CSS, React Router, Axios, Web Speech API
- **Backend:** Spring Boot, Spring Security (JWT), Spring Data JPA, MySQL, Apache PDFBox
- **AI:** OpenAI-compatible chat API (Groq free tier or DeepSeek)

## Structure
```
ai_interview_platform/
  backend/    Spring Boot REST API (port 8080)
  frontend/   React app (port 5173)
```

## Run locally
1. Create a MySQL database and set the password in `backend/src/main/resources/application.properties`.
2. Set the environment variable `DEEPSEEK_API_KEY` to your LLM API key (never commit it).
3. Start the backend: `cd backend && mvn spring-boot:run`
4. Start the frontend: `cd frontend && npm install && npm run dev`
5. Open http://localhost:5173 in Chrome or Edge.

## API
| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/auth/register, /api/auth/login | Get a JWT |
| POST | /api/interviews | Start an interview (job title, description, resume PDF) |
| POST | /api/interviews/{id}/answer | Submit an answer, get the next question |
| GET | /api/interviews/{id}/report | Score and feedback |
