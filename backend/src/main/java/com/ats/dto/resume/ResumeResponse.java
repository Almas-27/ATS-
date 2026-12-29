package com.ats.dto.resume;

import java.time.Instant;

public record ResumeResponse(
    Long id,
    Long candidateId,
    String fileName,
    String contentType,
    long fileSizeBytes,
    boolean active,
    Instant uploadedAt
) {}
