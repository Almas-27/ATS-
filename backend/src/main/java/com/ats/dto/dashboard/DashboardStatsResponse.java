package com.ats.dto.dashboard;

import java.util.Map;

public record DashboardStatsResponse(
    long totalJobs,
    long openJobs,
    long totalCandidates,
    long totalRecruiters,
    long totalApplications,
    long appliedCount,
    long shortlistedCount,
    long interviewScheduledCount,
    long selectedCount,
    long rejectedCount,
    long upcomingInterviews,
    double shortlistConversionRate,
    double interviewConversionRate,
    double selectionConversionRate,
    Map<String, Long> pipelineBreakdown
) {}
