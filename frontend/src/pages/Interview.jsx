import { useEffect, useRef, useState } from "react";
import { useLocation, useNavigate, useParams } from "react-router-dom";
import api from "../api";

// Browser speech-to-text (Chrome and Edge). Typing is the fallback.
const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;

function Circle({ label, active, color }) {
  return (
    <div className="flex flex-col items-center gap-3">
      <div
        className={`w-28 h-28 sm:w-36 sm:h-36 rounded-full flex items-center justify-center text-white text-lg font-medium transition-all ${color} ${
          active ? "ring-8 ring-offset-2 animate-pulse " + (color.includes("blue") ? "ring-blue-300" : "ring-green-300") : "opacity-70"
        }`}
      >
        {label === "AI Interviewer" ? "AI" : "You"}
      </div>
      <span className="text-sm text-gray-600">{label}</span>
    </div>
  );
}

export default function Interview() {
  const { id } = useParams();
  const { state } = useLocation();
  const navigate = useNavigate();

  const [question, setQuestion] = useState(state?.question || "");
  const [phase, setPhase] = useState("ready"); // ready | speaking | listening | thinking
  const [transcript, setTranscript] = useState("");
  const [error, setError] = useState("");

  const recRef = useRef(null);
  const listeningRef = useRef(false);
  const finalRef = useRef("");

  const stopAll = () => {
    window.speechSynthesis.cancel();
    listeningRef.current = false;
    try { recRef.current?.stop(); } catch { /* already stopped */ }
  };

  useEffect(() => {
    // The first question arrives from the Setup page. If it is missing (page refresh), go back.
    if (!state?.question) navigate("/setup", { replace: true });
    return stopAll;
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const speak = (text, onDone) => {
    window.speechSynthesis.cancel();
    const u = new SpeechSynthesisUtterance(text);
    u.lang = "en-IN";
    u.rate = 0.95;
    u.onend = onDone;
    u.onerror = onDone;
    setPhase("speaking");
    window.speechSynthesis.speak(u);
  };

  const startListening = () => {
    setTranscript("");
    finalRef.current = "";
    setPhase("listening");
    if (!SpeechRecognition) return; // user types the answer instead

    const rec = new SpeechRecognition();
    rec.lang = "en-IN";
    rec.continuous = true;
    rec.interimResults = true;

    rec.onresult = (e) => {
      let interim = "";
      for (let i = e.resultIndex; i < e.results.length; i++) {
        const text = e.results[i][0].transcript;
        if (e.results[i].isFinal) finalRef.current += text + " ";
        else interim += text;
      }
      setTranscript((finalRef.current + interim).trim());
    };
    // Chrome stops listening after a pause; keep it going until the user submits.
    rec.onend = () => {
      if (listeningRef.current) {
        try { rec.start(); } catch { /* ignore */ }
      }
    };
    rec.onerror = (e) => {
      if (e.error === "not-allowed") {
        listeningRef.current = false;
        setError("Microphone access is blocked. Allow the mic in the browser, or type your answer.");
      }
    };

    listeningRef.current = true;
    recRef.current = rec;
    try { rec.start(); } catch { /* ignore */ }
  };

  const begin = () => {
    setError("");
    speak(question, startListening);
  };

  const submit = async () => {
    const answer = transcript.trim();
    if (!answer) return setError("Say or type your answer first.");

    listeningRef.current = false;
    try { recRef.current?.stop(); } catch { /* ignore */ }
    setError("");
    setPhase("thinking");

    try {
      const { data } = await api.post(`/interviews/${id}/answer`, { answer });
      if (data.finished) {
        speak(data.question, () => navigate(`/report/${id}`));
      } else {
        setQuestion(data.question);
        speak(data.question, startListening);
      }
    } catch {
      setError("Could not send your answer. Check your connection and submit again.");
      setPhase("listening");
    }
  };

  const end = () => {
    stopAll();
    navigate("/setup");
  };

  const statusText = {
    ready: "Press Start when you are ready.",
    speaking: "The interviewer is speaking...",
    listening: "Your turn. Speak your answer, then press Submit answer.",
    thinking: "Thinking...",
  }[phase];

  return (
    <div className="min-h-screen flex flex-col items-center justify-center p-4 gap-6">
      <h1 className="text-2xl font-semibold">AI Interview</h1>

      <div className="flex items-center justify-center gap-10 sm:gap-20">
        <Circle label="AI Interviewer" active={phase === "speaking"} color="bg-blue-600" />
        <Circle label="You" active={phase === "listening"} color="bg-green-600" />
      </div>

      <p className="text-gray-600" aria-live="polite">{statusText}</p>

      {phase !== "ready" && (
        <div className="w-full max-w-xl bg-white rounded-xl shadow p-4">
          <p className="text-sm text-gray-500 mb-1">Question</p>
          <p className="font-medium">{question}</p>
        </div>
      )}

      {(phase === "listening" || phase === "thinking") && (
        <div className="w-full max-w-xl space-y-3">
          <label className="block text-sm text-gray-600" htmlFor="answer">
            Your answer {SpeechRecognition ? "(you can edit the text before submitting)" : "(type your answer)"}
          </label>
          <textarea
            id="answer" rows={4} value={transcript} disabled={phase === "thinking"}
            onChange={(e) => { setTranscript(e.target.value); finalRef.current = e.target.value + " "; }}
            className="w-full border rounded-md px-3 py-2 bg-white focus:outline-none focus:ring-2 focus:ring-green-500"
          />
          <button
            onClick={submit} disabled={phase === "thinking"}
            className="w-full bg-green-600 text-white rounded-md py-2 font-medium hover:bg-green-700 disabled:opacity-60"
          >
            Submit answer
          </button>
        </div>
      )}

      {error && <p className="text-sm text-red-600 max-w-xl text-center">{error}</p>}

      <div className="flex gap-4">
        {phase === "ready" && (
          <button onClick={begin} className="bg-blue-600 text-white rounded-md px-8 py-2 font-medium hover:bg-blue-700">
            Start
          </button>
        )}
        <button onClick={end} className="bg-red-600 text-white rounded-md px-8 py-2 font-medium hover:bg-red-700">
          End
        </button>
      </div>
    </div>
  );
}
