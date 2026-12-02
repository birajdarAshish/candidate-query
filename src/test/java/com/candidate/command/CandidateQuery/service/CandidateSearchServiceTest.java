package com.candidate.command.CandidateQuery.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.candidate.command.CandidateQuery.controller.CandidateSearchCriteria;
import com.candidate.command.CandidateQuery.domain.CandidateSearchDocument;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHitsImpl;
import org.springframework.data.elasticsearch.core.TotalHitsRelation;
import org.springframework.data.elasticsearch.core.query.Query;

class CandidateSearchServiceTest {

    @Test
    void searchesWithFiltersAndReturnsPagedElasticsearchHits() {
        ElasticsearchOperations operations = mock(ElasticsearchOperations.class);
        CandidateSearchDocument candidate = new CandidateSearchDocument();
        SearchHit<CandidateSearchDocument> hit = new SearchHit<>(
            "candidates_v1",
            "candidate-id",
            null,
            1.0f,
            null,
            null,
            null,
            null,
            null,
            null,
            candidate
        );
        SearchHitsImpl<CandidateSearchDocument> hits = new SearchHitsImpl<>(
            25,
            TotalHitsRelation.EQUAL_TO,
            1.0f,
            Duration.ZERO,
            null,
            null,
            List.of(hit),
            null,
            null,
            null
        );
        when(operations.search(any(Query.class), eq(CandidateSearchDocument.class))).thenReturn(hits);

        PageRequest pageable = PageRequest.of(1, 10);
        CandidateSearchCriteria criteria = new CandidateSearchCriteria(
            "engineer",
            "candidate-id",
            "Ada Lovelace",
            "ada@example.com",
            "+1-555-0100",
            "London",
            "Engineer",
            "Analytical Engines",
            List.of("Java"),
            BigDecimal.valueOf(3),
            BigDecimal.valueOf(8),
            14,
            30,
            BigDecimal.valueOf(80_000),
            BigDecimal.valueOf(150_000),
            "USD",
            "candidate summary",
            Instant.parse("2025-01-01T00:00:00Z"),
            Instant.parse("2025-12-31T23:59:59Z"),
            Instant.parse("2025-01-01T00:00:00Z"),
            Instant.parse("2025-12-31T23:59:59Z")
        );
        Page<CandidateSearchDocument> result = new CandidateSearchService(operations).search(
            criteria,
            pageable
        );

        ArgumentCaptor<Query> queryCaptor = ArgumentCaptor.forClass(Query.class);
        verify(operations).search(queryCaptor.capture(), eq(CandidateSearchDocument.class));
        NativeQuery nativeQuery = (NativeQuery) queryCaptor.getValue();
        assertEquals(1, nativeQuery.getQuery().bool().must().size());
        List<co.elastic.clients.elasticsearch._types.query_dsl.Query> filters =
            nativeQuery.getQuery().bool().filter();
        assertEquals(15, filters.size());

        List<co.elastic.clients.elasticsearch._types.query_dsl.Query> allQueries =
            flatten(nativeQuery.getQuery());
        Set<String> wildcardFields = allQueries.stream()
            .filter(co.elastic.clients.elasticsearch._types.query_dsl.Query::isWildcard)
            .map(query -> query.wildcard().field())
            .collect(Collectors.toSet());
        assertTrue(wildcardFields.containsAll(Set.of(
            "fullName.keyword",
            "email",
            "phone",
            "location",
            "currentTitle.keyword",
            "currentCompany.keyword",
            "skills",
            "currency",
            "summary"
        )));
        assertTrue(allQueries.stream().anyMatch(query -> query.isWildcard()
            && query.wildcard().field().equals("email")
            && query.wildcard().value().equals("*ada@example.com*")
            && query.wildcard().caseInsensitive()));
        assertTrue(allQueries.stream().anyMatch(query -> query.isIds()
            && query.ids().values().equals(List.of("candidate-id"))));
        assertEquals(
            Set.of("yearsOfExperience", "noticePeriodDays", "expectedSalary", "createdAt", "updatedAt"),
            allQueries.stream()
                .filter(co.elastic.clients.elasticsearch._types.query_dsl.Query::isRange)
                .map(query -> query.range().isDate()
                    ? query.range().date().field()
                    : query.range().number().field())
                .collect(Collectors.toSet())
        );
        assertTrue(allQueries.stream().anyMatch(query -> query.isMultiMatch()
            && query.multiMatch().fields().containsAll(List.of("fullName", "summary", "skills"))));
        assertTrue(allQueries.stream().anyMatch(query -> query.isMatch()
            && query.match().field().equals("summary")
            && query.match().operator().jsonValue().equals("and")));
        assertEquals(pageable, nativeQuery.getPageable());
        assertEquals(25, result.getTotalElements());
        assertSame(candidate, result.getContent().get(0));
    }

    private List<co.elastic.clients.elasticsearch._types.query_dsl.Query> flatten(
        co.elastic.clients.elasticsearch._types.query_dsl.Query query
    ) {
        List<co.elastic.clients.elasticsearch._types.query_dsl.Query> queries = new ArrayList<>();
        queries.add(query);
        if (query.isBool()) {
            queries.addAll(query.bool().must().stream().flatMap(child -> flatten(child).stream()).toList());
            queries.addAll(query.bool().filter().stream().flatMap(child -> flatten(child).stream()).toList());
            queries.addAll(query.bool().should().stream().flatMap(child -> flatten(child).stream()).toList());
        }
        return queries;
    }
}
