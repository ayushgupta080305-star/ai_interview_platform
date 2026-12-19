import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import api from "../api";

export default function Report() {
  const { id } = useParams();
  const [report, setReport] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    api.get(`/interviews/${id}/report`)
      .then((res) => setReport(res.data))
      .catch(() => setError("Could not load the report. Finish the interview first, then try again."));
  }, [id]);

  return (
    <div className="min-h-screen flex flex-col items-center p-4 gap-6">
      <h1 className="text-2xl font-semibold mt-6">Interview Report</h1>

      {error && <p className="text-red-600">{error}</p>}
      {!report && !error && <p className="text-gray-600">Generating your report...</p>}

      {report && (
        <>
          <div className="grid grid-cols-2 gap-4 w-full max-w-xl">
            <div className="bg-white rounded-xl shadow p-4 text-center">
              <p className="text-sm text-gray-500">Overall score</p>
              <p className="text-3xl font-semibold text-blue-700">{report.overallScore}%</p>
            </div>
            <div className="bg-white rounded-xl shadow p-4 text-center">
              <p className="text-sm text-gray-500">Correct answers</p>
              <p className="text-3xl font-semibold text-blue-700">{report.correctAnswers}</p>
            </div>
          </div>

          <div className="w-full max-w-xl bg-white rounded-xl shadow p-5">
            <h2 className="font-semibold border-b pb-2 mb-3">Detailed feedback</h2>
            <ul className="list-disc pl-5 space-y-2 text-sm">
              {report.feedback.map((f, i) => <li key={i}>{f}</li>)}
            </ul>
          </div>

          <Link to="/setup" className="bg-blue-600 text-white rounded-md px-6 py-2 font-medium hover:bg-blue-700">
            Practice again
          </Link>
        </>
      )}
    </div>
  );
}
