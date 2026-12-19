package com.smarthire.config;

import com.smarthire.entity.*;
import com.smarthire.repository.*;
import com.smarthire.service.RecommendationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Seeds initial demo accounts, skills, jobs, and applications on first startup
 * when the database is empty and app.seed-demo-data=true.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Value("${app.seed-demo-data:true}")
    private boolean seedDemoData;

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;
    private final RecommendationService recommendationService;

    public DataInitializer(
            UserRepository userRepository,
            SkillRepository skillRepository,
            StudentProfileRepository studentProfileRepository,
            RecruiterProfileRepository recruiterProfileRepository,
            JobRepository jobRepository,
            ApplicationRepository applicationRepository,
            PasswordEncoder passwordEncoder,
            RecommendationService recommendationService
    ) {
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.recruiterProfileRepository = recruiterProfileRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.passwordEncoder = passwordEncoder;
        this.recommendationService = recommendationService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedDemoData || userRepository.count() > 0) {
            return;
        }

        log.info("Seeding SmartHire demo data...");

        // 1. Seed core technical skills
        List<String> coreSkills = List.of(
                "Java", "Spring Boot", "SQL", "MySQL", "Python",
                "Machine Learning", "Scikit-learn", "Pandas", "NumPy",
                "HTML", "CSS", "JavaScript", "Bootstrap", "REST API",
                "Git", "Data Structures", "Algorithms", "Hibernate",
                "Thymeleaf", "Flask", "NLP", "Statistics"
        );
        for (String name : coreSkills) {
            skillRepository.findBySkillNameIgnoreCase(name)
                    .orElseGet(() -> skillRepository.save(new Skill(name)));
        }

        // 2. Admin user
        User admin = new User("Platform Admin", "admin@smarthire.local",
                passwordEncoder.encode("Admin@123"), Role.ADMIN);
        userRepository.save(admin);

        // 3. Recruiters
        User recUser1 = new User("Priya Sharma", "recruiter@technova.local",
                passwordEncoder.encode("Recruiter@123"), Role.RECRUITER);
        userRepository.save(recUser1);
        RecruiterProfile rec1 = new RecruiterProfile(recUser1, "TechNova Solutions");
        rec1.setCompanyDescription("Product engineering company specializing in cloud-native Java backends and enterprise SaaS platforms.");
        rec1.setLocation("Bengaluru");
        rec1.setWebsite("https://technova.example.com");
        recruiterProfileRepository.save(rec1);

        User recUser2 = new User("Rohan Verma", "hr@datapulse.local",
                passwordEncoder.encode("Recruiter@123"), Role.RECRUITER);
        userRepository.save(recUser2);
        RecruiterProfile rec2 = new RecruiterProfile(recUser2, "DataPulse Analytics");
        rec2.setCompanyDescription("Applied AI and analytics consultancy delivering forecasting, NLP, and BI systems.");
        rec2.setLocation("Gurugram");
        rec2.setWebsite("https://datapulse.example.com");
        recruiterProfileRepository.save(rec2);

        // 4. Students
        User stuUser1 = new User("Aarav Mehta", "student@smarthire.local",
                passwordEncoder.encode("Student@123"), Role.STUDENT);
        userRepository.save(stuUser1);
        StudentProfile stu1 = new StudentProfile(stuUser1);
        stu1.setCollege("Delhi Technological University");
        stu1.setDegree("B.Tech");
        stu1.setBranch("Mathematics and Computing");
        stu1.setGraduationYear(2026);
        stu1.setCgpa(8.7);
        stu1.setLocation("Bengaluru, Gurugram, Remote");
        stu1.setPreferredRoles("Java Backend Developer, Software Engineer");
        stu1.setExperienceYears(0.5);
        stu1.setBio("Final-year Mathematics and Computing student passionate about Java, Spring Boot REST APIs, databases, and applied ML.");
        stu1.setSkills(Set.of(
                findSkill("Java"), findSkill("Spring Boot"), findSkill("SQL"),
                findSkill("MySQL"), findSkill("Python"), findSkill("Git"),
                findSkill("REST API"), findSkill("Data Structures")
        ));
        studentProfileRepository.save(stu1);

        User stuUser2 = new User("Ananya Nair", "ananya@smarthire.local",
                passwordEncoder.encode("Student@123"), Role.STUDENT);
        userRepository.save(stuUser2);
        StudentProfile stu2 = new StudentProfile(stuUser2);
        stu2.setCollege("NIT Surathkal");
        stu2.setDegree("B.Tech");
        stu2.setBranch("Computer Science");
        stu2.setGraduationYear(2026);
        stu2.setCgpa(9.1);
        stu2.setLocation("Gurugram, Remote");
        stu2.setPreferredRoles("Machine Learning Intern, Data Analyst");
        stu2.setExperienceYears(1.0);
        stu2.setBio("ML enthusiast with hands-on projects in Scikit-learn, NLP, Pandas, and statistical modeling.");
        stu2.setSkills(Set.of(
                findSkill("Python"), findSkill("Machine Learning"), findSkill("Scikit-learn"),
                findSkill("Pandas"), findSkill("NumPy"), findSkill("SQL"),
                findSkill("Statistics"), findSkill("Flask")
        ));
        studentProfileRepository.save(stu2);

        // 5. Jobs
        Job j1 = createJob(rec1, "Java Backend Developer Intern", "TechNova Solutions",
                "Build and maintain RESTful backend APIs using Java 17, Spring Boot, Hibernate, and MySQL. Collaborate on code reviews, unit tests, and Git workflows.",
                "Java, Spring Boot, SQL, MySQL, REST API, Git",
                "Bengaluru", "Internship", "₹30,000 - ₹45,000/month", "0-1 years", 45);

        Job j2 = createJob(rec1, "Junior Full-Stack Java Engineer", "TechNova Solutions",
                "Develop web modules using Spring Boot, Thymeleaf, HTML, CSS, Bootstrap, and JavaScript backed by relational databases.",
                "Java, Spring Boot, HTML, CSS, JavaScript, Bootstrap, MySQL",
                "Remote", "Full-Time", "₹8 - 12 LPA", "0-2 years", 60);

        Job j3 = createJob(rec2, "Machine Learning Engineer Intern", "DataPulse Analytics",
                "Design interpretable recommendation and classification pipelines using Python, Scikit-learn, Pandas, NumPy, and Flask.",
                "Python, Machine Learning, Scikit-learn, Pandas, NumPy, Flask",
                "Gurugram", "Internship", "₹28,000 - ₹40,000/month", "Fresher", 30);

        Job j4 = createJob(rec2, "Data Analyst - SQL & Python", "DataPulse Analytics",
                "Analyze business datasets, build SQL reporting queries, automate ETL workflows with Python and Pandas, and present statistical insights.",
                "Python, SQL, Pandas, Statistics, MySQL",
                "Gurugram", "Full-Time", "₹6.5 - 9.5 LPA", "0-1 years", 50);

        Job j5 = createJob(rec1, "Software Engineer - Core Algorithms", "TechNova Solutions",
                "Work on high-throughput services requiring strong Data Structures, Algorithms, Java fundamentals, and relational schema design.",
                "Java, Data Structures, Algorithms, SQL, Git",
                "Hyderabad", "Full-Time", "₹10 - 15 LPA", "0-2 years", 40);

        Job j6 = createJob(rec2, "NLP Research Intern", "DataPulse Analytics",
                "Build text preprocessing, TF-IDF vectorization, and cosine similarity models for automated resume screening and job matching.",
                "Python, NLP, Machine Learning, Scikit-learn, Statistics",
                "Remote", "Internship", "₹25,000 - ₹35,000/month", "Fresher", 35);

        jobRepository.saveAll(List.of(j1, j2, j3, j4, j5, j6));

        // 6. Seed sample applications with real calculated match scores
        Application a1 = new Application(stu1, j1,
                recommendationService.calculateFallbackScore(stu1, j1).getFinalMatchScore());
        a1.setApplicationStatus(ApplicationStatus.SHORTLISTED);

        Application a2 = new Application(stu1, j5,
                recommendationService.calculateFallbackScore(stu1, j5).getFinalMatchScore());
        a2.setApplicationStatus(ApplicationStatus.UNDER_REVIEW);

        Application a3 = new Application(stu2, j3,
                recommendationService.calculateFallbackScore(stu2, j3).getFinalMatchScore());
        a3.setApplicationStatus(ApplicationStatus.SHORTLISTED);

        Application a4 = new Application(stu2, j6,
                recommendationService.calculateFallbackScore(stu2, j6).getFinalMatchScore());
        a4.setApplicationStatus(ApplicationStatus.APPLIED);

        applicationRepository.saveAll(List.of(a1, a2, a3, a4));

        log.info("SmartHire demo data seeded successfully.");
    }

    private Skill findSkill(String name) {
        return skillRepository.findBySkillNameIgnoreCase(name)
                .orElseGet(() -> skillRepository.save(new Skill(name)));
    }

    private Job createJob(
            RecruiterProfile recruiter,
            String title,
            String companyName,
            String description,
            String requiredSkills,
            String location,
            String jobType,
            String salaryRange,
            String experienceRequired,
            int daysFromNow
    ) {
        Job job = new Job();
        job.setRecruiter(recruiter);
        job.setTitle(title);
        job.setCompanyName(companyName);
        job.setDescription(description);
        job.setRequiredSkills(requiredSkills);
        job.setLocation(location);
        job.setJobType(jobType);
        job.setSalaryRange(salaryRange);
        job.setExperienceRequired(experienceRequired);
        job.setApplicationDeadline(LocalDate.now().plusDays(daysFromNow));
        job.setStatus(JobStatus.ACTIVE);
        return job;
    }
}
