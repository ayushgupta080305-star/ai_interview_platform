import { useState } from "react";
import { useNavigate } from "react-router-dom";
import api from "../api";

export default function Setup() {
  const navigate = useNavigate();
  const [jobTitle, setJobTitle] = useState("");
  const [jobDescription, setJobDescription] = useState("");
  const [resume, setResume] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  const logout = () => {
    localStorage.removeItem("token");
    navigate("/login");
  };

  const start = async (e) => {
    e.preventDefault();
    setError("");
    if (!resume) return setError("Choose your resume as a PDF file.");
    if (!resume.name.toLowerCase().endsWith(".pdf")) return setError("Only PDF files are allowed.");

    const form = new FormData();
    form.append("jobTitle", jobTitle);
    form.append("jobDescription", jobDescription);
    form.append("resume", resume);

    setLoading(true);
    try {
      const { data } = await api.post("/interviews", form);
      navigate(`/interview/${data.interviewId}`, { state: { question: data.question } });
    } catch (err) {
      const status = err.response?.status;
      if (status === 400) setError("The resume could not be read. Upload a text-based PDF.");
      else setError("Could not start the interview. Check the backend and the AI key, then try again.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center p-4">
      <form onSubmit={start} className="w-full max-w-md bg-white rounded-xl shadow p-6 space-y-4">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-semibold">AI Interview</h1>
          <button type="button" onClick={logout} className="text-sm text-gray-500 hover:underline">
            Log out
          </button>
        </div>

        <div>
          <label className="block text-sm mb-1" htmlFor="title">Job Title</label>
          <input
            id="title" required value={jobTitle} onChange={(e) => setJobTitle(e.target.value)}
            placeholder="Enter Job Title"
            className="w-full border rounded-md px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>

        <div>
          <label className="block text-sm mb-1" htmlFor="jd">Job Description</label>
          <textarea
            id="jd" required rows={4} value={jobDescription}
            onChange={(e) => setJobDescription(e.target.value)}
            placeholder="Enter Job Description"
            className="w-full border rounded-md px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
          />
        </div>

        <div>
          <label className="block text-sm mb-1" htmlFor="resume">Resume (PDF)</label>
          <input
            id="resume" type="file" accept="application/pdf"
            onChange={(e) => setResume(e.target.files[0] || null)}
            className="w-full border rounded-md px-3 py-2 bg-white"
          />
        </div>

        {error && <p className="text-sm text-red-600">{error}</p>}

        <button
          type="submit" disabled={loading}
          className="w-full bg-blue-600 text-white rounded-md py-2 font-medium hover:bg-blue-700 disabled:opacity-60"
        >
          {loading ? "Preparing your interview..." : "Start Interview"}
        </button>
      </form>
    </div>
  );
}
