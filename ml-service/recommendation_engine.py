"""
SmartHire AI-Powered Recommendation Engine.

Uses Scikit-learn's TfidfVectorizer and cosine_similarity combined with
explicit case-insensitive skill matching, location compatibility, and
experience compatibility to compute explainable 0-100 match scores.

Weighted Scoring Formula:
    Final Match Score =
        0.50 * Skill Match Score
      + 0.30 * TF-IDF Similarity Score
      + 0.10 * Location Match Score
      + 0.10 * Experience Compatibility Score
"""

from __future__ import annotations

import math
import re
from collections import Counter
from typing import Any, Dict, List, Set, Tuple

import numpy as np
import pandas as pd

try:
    from sklearn.feature_extraction.text import TfidfVectorizer
    from sklearn.metrics.pairwise import cosine_similarity

    SKLEARN_AVAILABLE = True
except ImportError:  # Fallback only if scikit-learn is missing in environment
    SKLEARN_AVAILABLE = False

# Transparent formula weights (sum = 1.0)
WEIGHT_SKILL = 0.50
WEIGHT_TFIDF = 0.30
WEIGHT_LOCATION = 0.10
WEIGHT_EXPERIENCE = 0.10

# Minimal English stopword set used solely by the non-sklearn fallback
_STOP_WORDS = {
    "a", "an", "and", "are", "as", "at", "be", "by", "for", "from", "has",
    "have", "in", "is", "it", "of", "on", "or", "that", "the", "this", "to",
    "was", "were", "will", "with", "you", "your", "we", "our", "their", "they",
}


def preprocess_text(text: str | None) -> str:
    """Lowercase text and remove unnecessary punctuation while keeping tech tokens."""
    if not text:
        return ""
    cleaned = text.lower()
    # Keep alphanumerics, +, #, ., and spaces (preserves C++, C#, Node.js, Spring Boot)
    cleaned = re.sub(r"[^a-z0-9+#.\s]", " ", cleaned)
    cleaned = re.sub(r"\s+", " ", cleaned).strip()
    return cleaned


def parse_skills(raw_skills: Any) -> List[str]:
    """Normalize a list or comma-separated string of skills into deduplicated clean names."""
    if raw_skills is None:
        return []
    if isinstance(raw_skills, str):
        parts = [p.strip() for p in re.split(r"[,;\n|]+", raw_skills)]
    elif isinstance(raw_skills, (list, tuple, set)):
        parts = [str(p).strip() for p in raw_skills]
    else:
        return []

    seen: Set[str] = set()
    normalized: List[str] = []
    for skill in parts:
        if not skill:
            continue
        key = skill.lower()
        if key not in seen:
            seen.add(key)
            normalized.append(skill)
    return normalized


def compute_skill_match(
    student_skills: List[str], required_skills: List[str]
) -> Tuple[float, List[str], List[str]]:
    """
    Calculate case-insensitive required skill overlap percentage.

    Returns:
        (score_0_to_100, matched_skills, missing_skills)
    """
    if not required_skills:
        # Neutral score when a job specifies no required skills
        return (50.0, [], [])

    student_map = {s.lower().strip(): s for s in student_skills if s.strip()}
    matched: List[str] = []
    missing: List[str] = []

    for req in required_skills:
        key = req.lower().strip()
        if not key:
            continue
        if key in student_map:
            matched.append(req)
        else:
            missing.append(req)

    total_required = len(matched) + len(missing)
    if total_required == 0:
        return (50.0, [], [])

    score = (len(matched) / total_required) * 100.0
    return (round(score, 2), matched, missing)


def _fallback_tfidf_cosine(student_doc: str, job_docs: List[str]) -> List[float]:
    """Pure-Python TF-IDF cosine similarity fallback if scikit-learn is unavailable."""
    docs = [student_doc] + job_docs
    tokenized: List[List[str]] = []
    for d in docs:
        tokens = [
            t for t in preprocess_text(d).split()
            if t and t not in _STOP_WORDS and len(t) > 1
        ]
        tokenized.append(tokens)

    vocab: Dict[str, int] = {}
    df: Counter[str] = Counter()
    for tokens in tokenized:
        for t in set(tokens):
            df[t] += 1
    for idx, t in enumerate(sorted(df.keys())):
        vocab[t] = idx

    if not vocab:
        return [0.0 for _ in job_docs]

    n_docs = len(docs)
    vectors: List[np.ndarray] = []
    for tokens in tokenized:
        vec = np.zeros(len(vocab), dtype=float)
        tf = Counter(tokens)
        for term, count in tf.items():
            idf = math.log((1 + n_docs) / (1 + df[term])) + 1.0
            vec[vocab[term]] = count * idf
        norm = np.linalg.norm(vec)
        if norm > 0:
            vec = vec / norm
        vectors.append(vec)

    s_vec = vectors[0]
    scores: List[float] = []
    for j_vec in vectors[1:]:
        sim = float(np.dot(s_vec, j_vec))
        scores.append(max(0.0, min(100.0, sim * 100.0)))
    return scores


def compute_tfidf_similarities(student_doc: str, job_docs: List[str]) -> List[float]:
    """Compute TF-IDF cosine similarity between student profile and all job documents."""
    if not job_docs:
        return []
    clean_student = preprocess_text(student_doc)
    clean_jobs = [preprocess_text(doc) for doc in job_docs]

    if not clean_student or all(not j for j in clean_jobs):
        return [0.0 for _ in job_docs]

    if not SKLEARN_AVAILABLE:
        return [round(s, 2) for s in _fallback_tfidf_cosine(clean_student, clean_jobs)]

    corpus = [clean_student] + clean_jobs
    try:
        vectorizer = TfidfVectorizer(
            stop_words="english",
            lowercase=True,
            ngram_range=(1, 2),
            token_pattern=r"(?u)\b[a-zA-Z0-9+#.]{2,}\b",
        )
        tfidf_matrix = vectorizer.fit_transform(corpus)
        similarities = cosine_similarity(tfidf_matrix[0:1], tfidf_matrix[1:]).flatten()
        return [round(float(max(0.0, min(1.0, sim)) * 100.0), 2) for sim in similarities]
    except ValueError:
        # Happens if every document consists solely of stop words
        return [0.0 for _ in job_docs]


def compute_location_score(student_location: str | None, job_location: str | None) -> float:
    """
    Compute location compatibility on a 0-100 scale.
    - Remote / Work From Home always returns 100.
    - Exact or substring match returns 100.
    - Missing preference returns neutral 60.
    - Different cities return 30.
    """
    j_loc = (job_location or "").strip().lower()
    s_loc = (student_location or "").strip().lower()

    if not j_loc:
        return 60.0
    if "remote" in j_loc or "work from home" in j_loc or "wfh" in j_loc:
        return 100.0
    if not s_loc:
        return 60.0

    # Support comma-separated preferred locations (e.g., "Bengaluru, Noida, Remote")
    preferred_list = [p.strip() for p in re.split(r"[,;/|]+", s_loc) if p.strip()]
    for pref in preferred_list:
        if pref == j_loc or pref in j_loc or j_loc in pref:
            return 100.0
        if "remote" in pref and "hybrid" in j_loc:
            return 80.0

    if "hybrid" in j_loc:
        return 50.0
    return 30.0


def _extract_required_years(exp_text: str | None) -> float:
    """Parse minimum required years from strings like '0-2 years', 'Fresher', '2+ yrs'."""
    if not exp_text:
        return 0.0
    low = exp_text.strip().lower()
    if any(k in low for k in ["fresher", "intern", "entry", "0 year", "0-"]):
        return 0.0
    match = re.search(r"(\d+(?:\.\d+)?)", low)
    if match:
        return float(match.group(1))
    return 0.0


def compute_experience_score(
    student_experience: float | int | str | None, job_experience: str | None
) -> float:
    """
    Compute experience compatibility on a 0-100 scale.
    """
    try:
        s_years = float(student_experience) if student_experience is not None and student_experience != "" else 0.0
    except (TypeError, ValueError):
        s_years = 0.0
    s_years = max(0.0, s_years)

    req_years = _extract_required_years(job_experience)

    if req_years <= 0.0:
        return 100.0
    if s_years >= req_years:
        return 100.0

    gap = req_years - s_years
    if gap <= 1.0:
        return 75.0
    if gap <= 2.0:
        return 50.0
    return 25.0


def categorize_score(score: float) -> str:
    """Map numeric match score to human-readable compatibility category."""
    if score >= 80.0:
        return "Excellent Match"
    if score >= 60.0:
        return "Good Match"
    if score >= 40.0:
        return "Moderate Match"
    return "Low Match"


def build_explanation(
    matched_skills: List[str],
    missing_skills: List[str],
    tfidf_score: float,
    location_score: float,
    experience_score: float,
    is_cold_start: bool,
    job_location: str,
) -> str:
    """Generate a concise, transparent natural-language explanation."""
    reasons: List[str] = []

    if is_cold_start:
        reasons.append(
            "Complete your profile with technical skills to receive more personalized recommendations."
        )

    if matched_skills:
        top_skills = ", ".join(matched_skills[:4])
        if len(matched_skills) > 4:
            reasons.append(
                f"Strong match with your {top_skills}, and {len(matched_skills) - 4} more required skills."
            )
        else:
            reasons.append(f"Matches your {top_skills} skills.")
    elif missing_skills:
        sample_missing = ", ".join(missing_skills[:3])
        reasons.append(f"Consider learning {sample_missing} to strengthen your fit for this role.")

    if tfidf_score >= 60.0:
        reasons.append("Job description is highly relevant to your profile.")
    elif tfidf_score >= 35.0:
        reasons.append("Job responsibilities align moderately with your background.")

    if location_score >= 100.0:
        if "remote" in (job_location or "").lower():
            reasons.append("Offers remote flexibility matching your preferences.")
        else:
            reasons.append(f"Preferred location matches {job_location}.")

    if experience_score >= 100.0:
        reasons.append("Experience level is compatible with this role.")

    if not reasons:
        reasons.append("General recommendation based on currently active openings.")

    return " ".join(reasons)


def _clamp_score(value: float) -> float:
    return round(max(0.0, min(100.0, float(value))), 2)


def recommend_jobs(student: Dict[str, Any], jobs: List[Dict[str, Any]]) -> List[Dict[str, Any]]:
    """
    Score and rank available jobs for a given student profile.

    Parameters
    ----------
    student : dict
        Expected keys: skills, preferredRoles, education, location,
        experienceYears, bio (all optional for cold-start safety).
    jobs : list[dict]
        Each job dict contains: id, title, description, requiredSkills,
        location, experienceRequired, companyName (optional).

    Returns
    -------
    list[dict]
        Sorted descending by finalMatchScore with full score breakdown.
    """
    if not jobs:
        return []

    student_skills = parse_skills(student.get("skills"))
    preferred_roles = str(student.get("preferredRoles") or "").strip()
    education = str(student.get("education") or "").strip()
    student_location = str(student.get("location") or "").strip()
    bio = str(student.get("bio") or "").strip()
    experience_years = student.get("experienceYears", 0.0)

    is_cold_start = len(student_skills) == 0 and not preferred_roles and not bio

    # Build rich student profile text document for TF-IDF vectorization
    # Repeat skills lightly so core technical competencies carry strong signal
    student_doc_parts = [
        " ".join(student_skills),
        " ".join(student_skills),
        preferred_roles,
        education,
        bio,
    ]
    student_doc = " ".join(p for p in student_doc_parts if p).strip()

    # Build job documents using pandas DataFrame for clean tabular handling
    jobs_df = pd.DataFrame(jobs)
    job_docs: List[str] = []
    for _, row in jobs_df.iterrows():
        req_skills_str = " ".join(parse_skills(row.get("requiredSkills")))
        doc = " ".join([
            str(row.get("title") or ""),
            req_skills_str,
            req_skills_str,
            str(row.get("description") or ""),
        ]).strip()
        job_docs.append(doc)

    tfidf_scores = compute_tfidf_similarities(student_doc, job_docs)

    results: List[Dict[str, Any]] = []
    for idx, (_, row) in enumerate(jobs_df.iterrows()):
        job_id = row.get("id")
        required_skills = parse_skills(row.get("requiredSkills"))
        job_location = str(row.get("location") or "")
        job_experience = str(row.get("experienceRequired") or "")

        skill_score, matched_skills, missing_skills = compute_skill_match(
            student_skills, required_skills
        )
        tfidf_score = tfidf_scores[idx] if idx < len(tfidf_scores) else 0.0
        location_score = compute_location_score(student_location, job_location)
        experience_score = compute_experience_score(experience_years, job_experience)

        if is_cold_start:
            # Cold-start: give gentle baseline using location & experience compatibility
            final_score = _clamp_score(
                0.50 * 40.0 + 0.30 * 25.0 + 0.10 * location_score + 0.10 * experience_score
            )
        else:
            final_score = _clamp_score(
                WEIGHT_SKILL * skill_score
                + WEIGHT_TFIDF * tfidf_score
                + WEIGHT_LOCATION * location_score
                + WEIGHT_EXPERIENCE * experience_score
            )

        category = categorize_score(final_score)
        explanation = build_explanation(
            matched_skills=matched_skills,
            missing_skills=missing_skills,
            tfidf_score=tfidf_score,
            location_score=location_score,
            experience_score=experience_score,
            is_cold_start=is_cold_start,
            job_location=job_location,
        )

        results.append({
            "jobId": job_id,
            "finalMatchScore": final_score,
            "skillMatchScore": _clamp_score(skill_score),
            "tfidfSimilarityScore": _clamp_score(tfidf_score),
            "locationScore": _clamp_score(location_score),
            "experienceScore": _clamp_score(experience_score),
            "matchCategory": category,
            "matchedSkills": matched_skills,
            "missingSkills": missing_skills,
            "explanation": explanation,
        })

    # Sort best match first; break ties deterministically by skill match then jobId
    results.sort(
        key=lambda r: (
            r["finalMatchScore"],
            r["skillMatchScore"],
            r["tfidfSimilarityScore"],
        ),
        reverse=True,
    )
    return results
