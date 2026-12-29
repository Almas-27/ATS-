package com.ats.service;

import com.ats.dto.application.MatchResultDTO;
import com.ats.dto.candidate.CandidateProfileRequest;
import com.ats.dto.candidate.CandidateProfileResponse;
import com.ats.dto.candidate.CandidateSkillDTO;
import com.ats.entity.Candidate;
import com.ats.entity.CandidateSkill;
import com.ats.entity.Job;
import com.ats.entity.Resume;
import com.ats.entity.Skill;
import com.ats.exception.ForbiddenException;
import com.ats.exception.ResourceNotFoundException;
import com.ats.mapper.AtsMapper;
import com.ats.repository.CandidateRepository;
import com.ats.repository.ResumeRepository;
import com.ats.security.UserPrincipal;
import com.ats.entity.enums.Role;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class CandidateService {

    private final CandidateRepository candidateRepository;
    private final ResumeRepository resumeRepository;
    private final SkillService skillService;
    private final JobService jobService;
    private final SkillMatchService skillMatchService;
    private final AtsMapper mapper;

    public CandidateService(
            CandidateRepository candidateRepository,
            ResumeRepository resumeRepository,
            SkillService skillService,
            JobService jobService,
            SkillMatchService skillMatchService,
            AtsMapper mapper
    ) {
        this.candidateRepository = candidateRepository;
        this.resumeRepository = resumeRepository;
        this.skillService = skillService;
        this.jobService = jobService;
        this.skillMatchService = skillMatchService;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public CandidateProfileResponse getMyProfile(UserPrincipal principal) {
        Candidate candidate = findByUserId(principal.getId());
        Resume activeResume = resumeRepository
                .findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(candidate.getId())
                .orElse(null);
        return mapper.toCandidateProfileResponse(candidate, activeResume);
    }

    @Transactional(readOnly = true)
    public CandidateProfileResponse getCandidateById(Long candidateId, UserPrincipal principal) {
        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found with id: " + candidateId));

        if (principal.getRole() == Role.CANDIDATE && !candidate.getUser().getId().equals(principal.getId())) {
            throw new ForbiddenException("You cannot view another candidate's profile");
        }
        Resume activeResume = resumeRepository
                .findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(candidate.getId())
                .orElse(null);
        return mapper.toCandidateProfileResponse(candidate, activeResume);
    }

    @Transactional
    public CandidateProfileResponse updateMyProfile(CandidateProfileRequest request, UserPrincipal principal) {
        Candidate candidate = findByUserId(principal.getId());

        candidate.setPhone(request.phone());
        candidate.setLocation(request.location());
        candidate.setHeadline(request.headline());
        candidate.setYearsOfExperience(request.yearsOfExperience());
        candidate.setSummary(request.summary());
        candidate.setLinkedinUrl(request.linkedinUrl());
        candidate.setPortfolioUrl(request.portfolioUrl());

        if (request.skills() != null) {
            syncSkills(candidate, request.skills());
        }

        candidate = candidateRepository.save(candidate);
        Resume activeResume = resumeRepository
                .findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(candidate.getId())
                .orElse(null);
        return mapper.toCandidateProfileResponse(candidate, activeResume);
    }

    @Transactional(readOnly = true)
    public MatchResultDTO previewMatchForJob(Long jobId, UserPrincipal principal) {
        Candidate candidate = findByUserId(principal.getId());
        Job job = jobService.findJob(jobId);
        Resume activeResume = resumeRepository
                .findFirstByCandidateIdAndActiveTrueOrderByUploadedAtDesc(candidate.getId())
                .orElse(null);
        return skillMatchService.calculateMatch(job, candidate, activeResume);
    }

    public Candidate findByUserId(Long userId) {
        return candidateRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate profile not found"));
    }

    private void syncSkills(Candidate candidate, List<CandidateSkillDTO> skillDTOs) {
        candidate.getSkills().clear();
        Set<Long> seenIds = new HashSet<>();
        for (CandidateSkillDTO dto : skillDTOs) {
            if (dto.skillName() == null || dto.skillName().isBlank()) continue;
            Skill skill = skillService.findOrCreate(dto.skillName());
            if (seenIds.add(skill.getId())) {
                candidate.getSkills().add(new CandidateSkill(candidate, skill, dto.proficiencyLevel()));
            }
        }
    }
}
