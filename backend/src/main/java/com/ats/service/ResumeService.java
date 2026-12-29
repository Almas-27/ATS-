package com.ats.service;

import com.ats.dto.resume.ResumeResponse;
import com.ats.entity.Candidate;
import com.ats.entity.Resume;
import com.ats.entity.enums.Role;
import com.ats.exception.ForbiddenException;
import com.ats.exception.ResourceNotFoundException;
import com.ats.mapper.AtsMapper;
import com.ats.repository.ResumeRepository;
import com.ats.security.UserPrincipal;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class ResumeService {

    public record ResumeDownload(Resume metadata, Resource resource) {}

    private final ResumeRepository resumeRepository;
    private final CandidateService candidateService;
    private final FileStorageService fileStorageService;
    private final AtsMapper mapper;

    public ResumeService(
            ResumeRepository resumeRepository,
            CandidateService candidateService,
            FileStorageService fileStorageService,
            AtsMapper mapper
    ) {
        this.resumeRepository = resumeRepository;
        this.candidateService = candidateService;
        this.fileStorageService = fileStorageService;
        this.mapper = mapper;
    }

    @Transactional
    public ResumeResponse upload(MultipartFile file, UserPrincipal principal) {
        Candidate candidate = candidateService.findByUserId(principal.getId());

        String storedPath = fileStorageService.storePdf(file);
        String extractedText = fileStorageService.extractPdfText(storedPath);

        // Deactivate previous active resumes
        List<Resume> existing = resumeRepository.findByCandidateIdOrderByUploadedAtDesc(candidate.getId());
        for (Resume old : existing) {
            old.setActive(false);
        }
        resumeRepository.saveAll(existing);

        Resume resume = new Resume();
        resume.setCandidate(candidate);
        resume.setFileName(file.getOriginalFilename() == null ? "resume.pdf" : file.getOriginalFilename());
        resume.setStoredPath(storedPath);
        resume.setContentType("application/pdf");
        resume.setFileSizeBytes(file.getSize());
        resume.setExtractedText(extractedText);
        resume.setActive(true);

        resume = resumeRepository.save(resume);
        return mapper.toResumeResponse(resume);
    }

    @Transactional(readOnly = true)
    public List<ResumeResponse> getMyResumes(UserPrincipal principal) {
        Candidate candidate = candidateService.findByUserId(principal.getId());
        return resumeRepository.findByCandidateIdOrderByUploadedAtDesc(candidate.getId())
                .stream()
                .map(mapper::toResumeResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResumeDownload download(Long resumeId, UserPrincipal principal) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + resumeId));

        if (principal.getRole() == Role.CANDIDATE
                && !resume.getCandidate().getUser().getId().equals(principal.getId())) {
            throw new ForbiddenException("You can only download your own resume");
        }
        Resource resource = fileStorageService.loadAsResource(resume.getStoredPath());
        return new ResumeDownload(resume, resource);
    }

    @Transactional
    public void delete(Long resumeId, UserPrincipal principal) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found with id: " + resumeId));

        if (principal.getRole() != Role.ADMIN
                && !resume.getCandidate().getUser().getId().equals(principal.getId())) {
            throw new ForbiddenException("You can only delete your own resume");
        }
        String storedPath = resume.getStoredPath();
        resumeRepository.delete(resume);
        fileStorageService.deleteQuietly(storedPath);
    }
}
