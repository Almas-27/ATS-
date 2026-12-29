package com.ats.controller;

import com.ats.dto.application.MatchResultDTO;
import com.ats.dto.candidate.CandidateProfileRequest;
import com.ats.dto.candidate.CandidateProfileResponse;
import com.ats.security.UserPrincipal;
import com.ats.service.CandidateService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/candidates")
public class CandidateController {

    private final CandidateService candidateService;

    public CandidateController(CandidateService candidateService) {
        this.candidateService = candidateService;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<CandidateProfileResponse> getMyProfile(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(candidateService.getMyProfile(principal));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<CandidateProfileResponse> updateMyProfile(
            @Valid @RequestBody CandidateProfileRequest request,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(candidateService.updateMyProfile(request, principal));
    }

    @GetMapping("/me/match/{jobId}")
    @PreAuthorize("hasRole('CANDIDATE')")
    public ResponseEntity<MatchResultDTO> previewJobMatch(
            @PathVariable Long jobId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(candidateService.previewMatchForJob(jobId, principal));
    }

    @GetMapping("/{candidateId}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN', 'CANDIDATE')")
    public ResponseEntity<CandidateProfileResponse> getById(
            @PathVariable Long candidateId,
            @AuthenticationPrincipal UserPrincipal principal
    ) {
        return ResponseEntity.ok(candidateService.getCandidateById(candidateId, principal));
    }
}
