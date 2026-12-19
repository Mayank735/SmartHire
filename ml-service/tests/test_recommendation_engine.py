"""
Unit tests for SmartHire's recommendation engine.
Compatible with both pytest and standard library unittest.
"""

import os
import sys
import unittest

sys.path.insert(0, os.path.abspath(os.path.join(os.path.dirname(__file__), "..")))

from recommendation_engine import (  # noqa: E402
    categorize_score,
    compute_experience_score,
    compute_location_score,
    compute_skill_match,
    compute_tfidf_similarities,
    recommend_jobs,
)


class TestRecommendationEngine(unittest.TestCase):

    def test_skill_matching_case_insensitive(self):
        student_skills = ["java", "Python", "SQL", "HTML", "Git"]
        required_skills = ["Java", "python", "sql", "Spring Boot", "MySQL"]
        score, matched, missing = compute_skill_match(student_skills, required_skills)
        self.assertEqual(score, 60.0)
        self.assertEqual(len(matched), 3)
        self.assertEqual(len(missing), 2)

    def test_tfidf_similarity_relevance(self):
        student_doc = "Java Spring Boot MySQL REST API Backend Developer"
        job_docs = [
            "Java Spring Boot backend microservices REST API MySQL developer",
            "Graphic Designer Adobe Photoshop Illustrator branding typography",
        ]
        scores = compute_tfidf_similarities(student_doc, job_docs)
        self.assertEqual(len(scores), 2)
        self.assertGreater(scores[0], scores[1])
        self.assertTrue(0.0 <= scores[0] <= 100.0)
        self.assertTrue(0.0 <= scores[1] <= 100.0)

    def test_final_score_formula_and_ordering(self):
        student = {
            "skills": ["Java", "Spring Boot", "SQL", "MySQL", "Git"],
            "preferredRoles": "Java Backend Developer",
            "education": "B.Tech Mathematics and Computing",
            "location": "Bengaluru",
            "experienceYears": 1,
            "bio": "Passionate about backend systems and REST APIs.",
        }
        jobs = [
            {
                "id": 101,
                "title": "Digital Marketing Intern",
                "description": "Manage SEO campaigns, social media ads, and content calendars.",
                "requiredSkills": "SEO, Social Media, Canva",
                "location": "Mumbai",
                "experienceRequired": "0-1 years",
            },
            {
                "id": 102,
                "title": "Java Backend Developer",
                "description": "Build Spring Boot REST APIs backed by MySQL and Git workflows.",
                "requiredSkills": "Java, Spring Boot, SQL, MySQL",
                "location": "Bengaluru",
                "experienceRequired": "0-2 years",
            },
        ]
        ranked = recommend_jobs(student, jobs)
        self.assertEqual(len(ranked), 2)
        self.assertEqual(ranked[0]["jobId"], 102)
        self.assertGreater(ranked[0]["finalMatchScore"], ranked[1]["finalMatchScore"])
        self.assertEqual(ranked[0]["skillMatchScore"], 100.0)
        self.assertEqual(ranked[0]["locationScore"], 100.0)
        self.assertEqual(ranked[0]["experienceScore"], 100.0)

        # Verify weighted formula bounds and accuracy
        top = ranked[0]
        expected = round(
            0.50 * top["skillMatchScore"]
            + 0.30 * top["tfidfSimilarityScore"]
            + 0.10 * top["locationScore"]
            + 0.10 * top["experienceScore"],
            2,
        )
        self.assertAlmostEqual(top["finalMatchScore"], expected, places=1)

    def test_score_range_validation(self):
        student = {"skills": ["Python", "Pandas"], "location": "Remote", "experienceYears": 5}
        jobs = [
            {
                "id": i,
                "title": f"Role {i}",
                "description": "Python data analysis pandas numpy" if i % 2 == 0 else "",
                "requiredSkills": "Python, Pandas, NumPy" if i % 2 == 0 else "",
                "location": "Remote",
                "experienceRequired": "0 years",
            }
            for i in range(1, 6)
        ]
        for rec in recommend_jobs(student, jobs):
            for key in [
                "finalMatchScore",
                "skillMatchScore",
                "tfidfSimilarityScore",
                "locationScore",
                "experienceScore",
            ]:
                self.assertGreaterEqual(rec[key], 0.0)
                self.assertLessEqual(rec[key], 100.0)

    def test_missing_profile_fields_cold_start(self):
        student = {}
        jobs = [
            {
                "id": 1,
                "title": "Software Engineer Trainee",
                "description": "Entry level software role.",
                "requiredSkills": "Java, SQL",
                "location": "Remote",
                "experienceRequired": "Fresher",
            }
        ]
        ranked = recommend_jobs(student, jobs)
        self.assertEqual(len(ranked), 1)
        self.assertTrue(0.0 <= ranked[0]["finalMatchScore"] <= 100.0)
        self.assertIn("Complete your profile", ranked[0]["explanation"])

    def test_empty_job_description_and_empty_list(self):
        self.assertEqual(recommend_jobs({"skills": ["Java"]}, []), [])
        ranked = recommend_jobs(
            {"skills": ["Java"]},
            [{"id": 9, "title": "Java Dev", "description": "", "requiredSkills": "Java", "location": "", "experienceRequired": ""}],
        )
        self.assertEqual(len(ranked), 1)
        self.assertEqual(ranked[0]["skillMatchScore"], 100.0)

    def test_location_and_experience_helpers(self):
        self.assertEqual(compute_location_score("Delhi", "Remote"), 100.0)
        self.assertEqual(compute_location_score("Bengaluru", "Bengaluru, India"), 100.0)
        self.assertEqual(compute_location_score("Delhi", "Chennai"), 30.0)
        self.assertEqual(compute_experience_score(0, "Fresher"), 100.0)
        self.assertEqual(compute_experience_score(2, "2+ years"), 100.0)
        self.assertEqual(compute_experience_score(1, "2 years"), 75.0)
        self.assertEqual(categorize_score(85), "Excellent Match")
        self.assertEqual(categorize_score(65), "Good Match")
        self.assertEqual(categorize_score(45), "Moderate Match")
        self.assertEqual(categorize_score(20), "Low Match")


if __name__ == "__main__":
    unittest.main()
