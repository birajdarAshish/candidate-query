package com.candidate.command.CandidateQuery.controller;

import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

class CandidateSearchCriteriaValidationTest {

    @Test
    void acceptsValidFiltersForEverySearchableField() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();

            assertTrue(validator.validate(validCriteria()).isEmpty());
        }
    }

    @Test
    void rejectsMalformedAndOutOfBoundsFilterValues() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            Validator validator = factory.getValidator();
            CandidateSearchCriteria criteria = new CandidateSearchCriteria(
                "q".repeat(5001),
                "not-a-uuid",
                "n".repeat(151),
                "e".repeat(151),
                "p".repeat(31),
                "l".repeat(121),
                "t".repeat(121),
                "c".repeat(121),
                invalidSkills(),
                new BigDecimal("-0.1"),
                new BigDecimal("1000.0"),
                -1,
                -2,
                new BigDecimal("-0.1"),
                new BigDecimal("1000000000000.00"),
                "X".repeat(11),
                "s".repeat(5001),
                null,
                null,
                null,
                null
            );

            Set<String> invalidProperties = validator.validate(criteria).stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(Collectors.toSet());

            assertTrue(invalidProperties.containsAll(Set.of(
                "q",
                "id",
                "fullName",
                "email",
                "phone",
                "location",
                "currentTitle",
                "currentCompany",
                "skills",
                "minYearsOfExperience",
                "maxYearsOfExperience",
                "minNoticePeriodDays",
                "maxNoticePeriodDays",
                "minExpectedSalary",
                "maxExpectedSalary",
                "currency",
                "summary"
            )), () -> "Unexpected validation properties: " + invalidProperties);
            assertTrue(invalidProperties.stream().anyMatch(path -> path.startsWith("skills[0]")));
            assertTrue(invalidProperties.stream().anyMatch(path -> path.startsWith("skills[1]")));
        }
    }

    private CandidateSearchCriteria validCriteria() {
        return new CandidateSearchCriteria(
            "engineer",
            "a951a2ac-d786-4e8d-a18e-40fbf4d42ed3",
            "Ada Lovelace",
            "ada@example.com",
            "+1-555-0100",
            "London",
            "Engineer",
            "Analytical Engines",
            List.of("Java"),
            new BigDecimal("3.5"),
            new BigDecimal("8.0"),
            0,
            30,
            new BigDecimal("80000.00"),
            new BigDecimal("150000.00"),
            "USD",
            "Experienced engineer",
            null,
            null,
            null,
            null
        );
    }

    private List<String> invalidSkills() {
        List<String> skills = new ArrayList<>();
        skills.add("");
        skills.add("s".repeat(101));
        skills.addAll(java.util.Collections.nCopies(49, "Java"));
        return skills;
    }
}
