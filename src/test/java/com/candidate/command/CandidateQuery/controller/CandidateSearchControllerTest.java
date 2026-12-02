package com.candidate.command.CandidateQuery.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.candidate.command.CandidateQuery.service.CandidateSearchService;

class CandidateSearchControllerTest {

    private final CandidateSearchService searchService = mock(CandidateSearchService.class);
    private final CandidateSearchController controller = new CandidateSearchController(searchService);

    @Test
    void rejectsReversedExperienceRange() {
        assertBadRange(criteria(new BigDecimal("5"), new BigDecimal("3"), null, null, null, null, null, null, null, null));
    }

    @Test
    void rejectsReversedNoticePeriodRange() {
        assertBadRange(criteria(null, null, 30, 10, null, null, null, null, null, null));
    }

    @Test
    void rejectsReversedSalaryRange() {
        assertBadRange(criteria(null, null, null, null, new BigDecimal("100000"), new BigDecimal("50000"), null, null, null, null));
    }

    @Test
    void rejectsReversedCreatedAtRange() {
        assertBadRange(criteria(null, null, null, null, null, null,
            Instant.parse("2025-12-31T00:00:00Z"), Instant.parse("2025-01-01T00:00:00Z"), null, null));
    }

    @Test
    void rejectsReversedUpdatedAtRange() {
        assertBadRange(criteria(null, null, null, null, null, null, null, null,
            Instant.parse("2025-12-31T00:00:00Z"), Instant.parse("2025-01-01T00:00:00Z")));
    }

    private void assertBadRange(CandidateSearchCriteria criteria) {
        ResponseStatusException exception = assertThrows(
            ResponseStatusException.class,
            () -> controller.search(criteria, 0, 20)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(searchService);
    }

    private CandidateSearchCriteria criteria(
        BigDecimal minYears,
        BigDecimal maxYears,
        Integer minNotice,
        Integer maxNotice,
        BigDecimal minSalary,
        BigDecimal maxSalary,
        Instant createdFrom,
        Instant createdTo,
        Instant updatedFrom,
        Instant updatedTo
    ) {
        return new CandidateSearchCriteria(
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            List.of(),
            minYears,
            maxYears,
            minNotice,
            maxNotice,
            minSalary,
            maxSalary,
            null,
            null,
            createdFrom,
            createdTo,
            updatedFrom,
            updatedTo
        );
    }
}
