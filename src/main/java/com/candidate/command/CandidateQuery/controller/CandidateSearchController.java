package com.candidate.command.CandidateQuery.controller;

import com.candidate.command.CandidateQuery.domain.CandidateSearchDocument;
import com.candidate.command.CandidateQuery.service.CandidateSearchService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/candidates")
@Validated
public class CandidateSearchController {

    private final CandidateSearchService candidateSearchService;

    public CandidateSearchController(CandidateSearchService candidateSearchService) {
        this.candidateSearchService = candidateSearchService;
    }

    @GetMapping("/search")
    public Page<CandidateSearchDocument> search(
        @Valid @ModelAttribute CandidateSearchCriteria criteria,
        @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
        @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        validateRanges(criteria);

        return candidateSearchService.search(criteria, PageRequest.of(page, size));
    }

    private void validateRanges(CandidateSearchCriteria criteria) {
        validateRange(criteria.minYearsOfExperience(), criteria.maxYearsOfExperience(),
            "minYearsOfExperience", "maxYearsOfExperience");
        validateRange(criteria.minNoticePeriodDays(), criteria.maxNoticePeriodDays(),
            "minNoticePeriodDays", "maxNoticePeriodDays");
        validateRange(criteria.minExpectedSalary(), criteria.maxExpectedSalary(),
            "minExpectedSalary", "maxExpectedSalary");
        validateRange(criteria.createdAtFrom(), criteria.createdAtTo(), "createdAtFrom", "createdAtTo");
        validateRange(criteria.updatedAtFrom(), criteria.updatedAtTo(), "updatedAtFrom", "updatedAtTo");
    }

    private <T extends Comparable<? super T>> void validateRange(
        T lowerBound,
        T upperBound,
        String lowerBoundName,
        String upperBoundName
    ) {
        if (lowerBound != null && upperBound != null && lowerBound.compareTo(upperBound) > 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                lowerBoundName + " must not exceed " + upperBoundName
            );
        }
    }
}
