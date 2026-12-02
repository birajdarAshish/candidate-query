package com.candidate.command.CandidateQuery.controller;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

public record CandidateSearchCriteria(
    @Size(max = 5000) String q,
    @Pattern(regexp = "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$")
    String id,
    @Size(max = 150)
    String fullName,
    @Size(max = 150)
    String email,
    @Size(max = 30)
    String phone,
    @Size(max = 120)
    String location,
    @Size(max = 120)
    String currentTitle,
    @Size(max = 120)
    String currentCompany,
    @Size(max = 50) List<@NotBlank @Size(max = 100) String> skills,
    @DecimalMin("0.0") @Digits(integer = 3, fraction = 1)
    BigDecimal minYearsOfExperience,
    @DecimalMin("0.0") @Digits(integer = 3, fraction = 1)
    BigDecimal maxYearsOfExperience,
    @Min(0) Integer minNoticePeriodDays,
    @Min(0) Integer maxNoticePeriodDays,
    @DecimalMin("0.0") @Digits(integer = 12, fraction = 2)
    BigDecimal minExpectedSalary,
    @DecimalMin("0.0") @Digits(integer = 12, fraction = 2)
    BigDecimal maxExpectedSalary,
    @Size(max = 10)
    String currency,
    @Size(max = 5000)
    String summary,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdAtFrom,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdAtTo,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant updatedAtFrom,
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant updatedAtTo
) {
}
