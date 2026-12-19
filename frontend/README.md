# AI Interview Preparation Platform - Frontend

React 18, Vite, Tailwind CSS, React Router, Axios. Voice uses the browser Web Speech API
(speechSynthesis for the AI's voice, SpeechRecognition for your voice). Use Chrome or Edge.

## Run
1. Start the backend first (http://localhost:8080)
2. npm install
3. npm run dev   (opens http://localhost:5173)

Optional: copy .env.example to .env to change the backend URL.

## Pages
- /login      Register or log in (JWT is saved in localStorage)
- /setup      Job title, job description, resume PDF
- /interview  Voice interview: AI speaks, you answer by voice, 5 questions
- /report     Overall score, correct answers, detailed feedback

## Notes
- Every API call carries the token through an Axios interceptor. A 401/403 sends you back to login.
- Allow microphone access when the browser asks. If speech recognition is not supported, type your answer.
- The backend must allow CORS for http://localhost:5173 (already set in the backend SecurityConfig).
