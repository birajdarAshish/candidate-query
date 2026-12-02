package com.candidate.command.CandidateQuery.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CandidateSnapshot(
    UUID id,
    String fullName,
    String email,
    String phone,
    String location,
    String currentTitle,
    String currentCompany,
    BigDecimal yearsOfExperience,
    Integer noticePeriodDays,
    BigDecimal expectedSalary,
    String currency,
    String summary,
    List<String> skills,
    Instant createdAt,
    Instant updatedAt
) {
}