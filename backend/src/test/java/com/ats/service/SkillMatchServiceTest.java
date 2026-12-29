package com.ats.service;

import com.ats.dto.application.MatchResultDTO;
import com.ats.entity.*;
import com.ats.entity.enums.ProficiencyLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class SkillMatchServiceTest {

    private SkillMatchService skillMatchService;

    @BeforeEach
    void setUp() {
        skillMatchService = new SkillMatchService();
    }

    @Test
    void calculatesExactWeightedMatchFromProfileSkills() {
        Job job = new Job();
        job.setRequiredSkills(Set.of(
                jobSkill(job, "java", 2),
                jobSkill(job, "spring boot", 2),
                jobSkill(job, "mysql", 1),
                jobSkill(job, "docker", 1)
        ));

        Candidate candidate = new Candidate();
        Set<CandidateSkill> skills = new HashSet<>();
        skills.add(new CandidateSkill(candidate, skill("java"), ProficiencyLevel.ADVANCED));
        skills.add(new CandidateSkill(candidate, skill("spring boot"), ProficiencyLevel.INTERMEDIATE));
        skills.add(new CandidateSkill(candidate, skill("mysql"), ProficiencyLevel.INTERMEDIATE));
        candidate.setSkills(skills);

        MatchResultDTO result = skillMatchService.calculateMatch(job, candidate, null);

        assertEquals(new BigDecimal("83.33"), result.score());
        assertEquals(5, result.matchedWeight());
        assertEquals(6, result.totalWeight());
        assertTrue(result.matchedSkills().containsAll(Set.of("java", "spring boot", "mysql")));
        assertEquals(1, result.missingSkills().size());
        assertEquals("docker", result.missingSkills().getFirst());
    }

    @Test
    void detectsSkillsFromResumeTextUsingWordBoundaries() {
        Job job = new Job();
        job.setRequiredSkills(Set.of(
                jobSkill(job, "java", 1),
                jobSkill(job, "react", 1)
        ));

        Candidate candidate = new Candidate();
        Resume resume = new Resume();
        resume.setExtractedText("Built microservices with Java 21 and Spring Boot. Not javascript only.");

        MatchResultDTO result = skillMatchService.calculateMatch(job, candidate, resume);

        assertEquals(new BigDecimal("50.00"), result.score());
        assertEquals(1, result.matchedFromResumeText().size());
        assertEquals("java", result.matchedFromResumeText().getFirst());
        assertTrue(result.missingSkills().contains("react"));
    }

    @Test
    void returnsHundredPercentWhenJobSpecifiesNoSkills() {
        Job job = new Job();
        job.setRequiredSkills(Set.of());
        Candidate candidate = new Candidate();

        MatchResultDTO result = skillMatchService.calculateMatch(job, candidate, null);
        assertEquals(new BigDecimal("100.00"), result.score());
    }

    private Skill skill(String name) {
        Skill s = new Skill(name);
        s.setId((long) name.hashCode());
        return s;
    }

    private JobSkill jobSkill(Job job, String name, int weight) {
        JobSkill js = new JobSkill();
        js.setJob(job);
        js.setSkill(skill(name));
        js.setRequired(true);
        js.setWeight(weight);
        return js;
    }
}
