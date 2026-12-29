package com.ats.service;

import com.ats.dto.application.MatchResultDTO;
import com.ats.entity.Candidate;
import com.ats.entity.Job;
import com.ats.entity.JobSkill;
import com.ats.entity.Resume;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Deterministic, transparent Resume-to-Job Skill Matching Engine.
 *
 * NOTE: This does NOT use AI or an LLM. It calculates an explainable weighted
 * overlap score between a job's required skills and:
 *   1. The candidate's structured profile skills (candidate_skills table).
 *   2. Exact word-boundary keyword matches found inside the candidate's active
 *      PDF resume text (extracted via Apache PDFBox).
 *
 * Formula:
 *   score = (sum of weights of matched job skills / sum of all job skill weights) * 100
 */
@Service
public class SkillMatchService {

    public MatchResultDTO calculateMatch(Job job, Candidate candidate, Resume resume) {
        Set<JobSkill> jobSkills = job.getRequiredSkills();
        if (jobSkills == null || jobSkills.isEmpty()) {
            return new MatchResultDTO(
                    BigDecimal.valueOf(100.00).setScale(2, RoundingMode.HALF_UP),
                    0, 0,
                    List.of(), List.of(), List.of(),
                    "No required skills specified for this job; default score of 100.0% applied."
            );
        }

        Set<String> profileSkills = new HashSet<>();
        if (candidate.getSkills() != null) {
            candidate.getSkills().forEach(cs ->
                    profileSkills.add(cs.getSkill().getName().trim().toLowerCase()));
        }

        String resumeTextLower = (resume != null && resume.getExtractedText() != null)
                ? resume.getExtractedText().toLowerCase()
                : "";

        int totalWeight = 0;
        int matchedWeight = 0;
        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();
        List<String> matchedFromResumeText = new ArrayList<>();

        List<JobSkill> sorted = jobSkills.stream()
                .sorted(Comparator.comparing(js -> js.getSkill().getName().toLowerCase()))
                .toList();

        for (JobSkill js : sorted) {
            String skillName = js.getSkill().getName().trim().toLowerCase();
            int weight = Math.max(js.getWeight(), 1);
            totalWeight += weight;

            if (profileSkills.contains(skillName)) {
                matchedWeight += weight;
                matchedSkills.add(skillName);
            } else if (!resumeTextLower.isEmpty() && containsWholeSkill(resumeTextLower, skillName)) {
                matchedWeight += weight;
                matchedSkills.add(skillName);
                matchedFromResumeText.add(skillName);
            } else {
                missingSkills.add(skillName);
            }
        }

        BigDecimal score = BigDecimal.valueOf(matchedWeight)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totalWeight), 2, RoundingMode.HALF_UP);

        String explanation = buildExplanation(score, matchedWeight, totalWeight,
                matchedSkills, missingSkills, matchedFromResumeText);

        return new MatchResultDTO(
                score,
                matchedWeight,
                totalWeight,
                matchedSkills,
                missingSkills,
                matchedFromResumeText,
                explanation
        );
    }

    private boolean containsWholeSkill(String text, String skill) {
        String escaped = Pattern.quote(skill);
        String regex = "(?<![a-z0-9])" + escaped + "(?![a-z0-9])";
        return Pattern.compile(regex).matcher(text).find();
    }

    private String buildExplanation(
            BigDecimal score,
            int matchedWeight,
            int totalWeight,
            List<String> matched,
            List<String> missing,
            List<String> fromResume
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Weighted skill match: %s%% (%d/%d weight points matched).",
                score.toPlainString(), matchedWeight, totalWeight));

        if (!matched.isEmpty()) {
            sb.append(" Matched: ").append(String.join(", ", matched)).append(".");
        }
        if (!fromResume.isEmpty()) {
            sb.append(" Detected via PDF keyword scan: ").append(String.join(", ", fromResume)).append(".");
        }
        if (!missing.isEmpty()) {
            sb.append(" Missing: ").append(String.join(", ", missing)).append(".");
        }
        return sb.toString();
    }
}
