"""
SmartHire Flask ML Recommendation Microservice.

Exposes:
    GET  /health     - Service health check and engine backend status
    POST /recommend  - Computes ranked job recommendations for a student profile
"""

from __future__ import annotations

import os
from flask import Flask, jsonify, request

from recommendation_engine import SKLEARN_AVAILABLE, recommend_jobs

app = Flask(__name__)


@app.route("/health", methods=["GET"])
def health_check():
    """Simple readiness probe used by Spring Boot and developers."""
    return jsonify({
        "status": "UP",
        "service": "SmartHire ML Recommendation Service",
        "sklearnAvailable": SKLEARN_AVAILABLE,
    }), 200


@app.route("/recommend", methods=["POST"])
def recommend():
    """
    Accepts JSON payload:
    {
      "student": {
        "skills": ["Java", "Python", "SQL"],
        "preferredRoles": "Backend Developer",
        "education": "B.Tech Mathematics and Computing",
        "location": "Bengaluru",
        "experienceYears": 0,
        "bio": "..."
      },
      "jobs": [
        {
          "id": 1,
          "title": "Java Backend Developer",
          "companyName": "TechNova",
          "description": "...",
          "requiredSkills": "Java, Spring Boot, SQL",
          "location": "Bengaluru",
          "experienceRequired": "0-1 years"
        }
      ]
    }
    """
    payload = request.get_json(silent=True)
    if not isinstance(payload, dict):
        return jsonify({"error": "Invalid JSON request body."}), 400

    student = payload.get("student") or {}
    jobs = payload.get("jobs")

    if not isinstance(student, dict):
        return jsonify({"error": "'student' must be a JSON object."}), 400
    if not isinstance(jobs, list):
        return jsonify({"error": "'jobs' must be a JSON array."}), 400

    recommendations = recommend_jobs(student, jobs)
    return jsonify({
        "count": len(recommendations),
        "recommendations": recommendations,
    }), 200


if __name__ == "__main__":
    host = os.environ.get("ML_SERVICE_HOST", "127.0.0.1")
    port = int(os.environ.get("ML_SERVICE_PORT", "5000"))
    app.run(host=host, port=port, debug=False)
