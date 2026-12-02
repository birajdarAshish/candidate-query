package com.candidate.command.CandidateQuery.service;

import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.candidate.command.CandidateQuery.controller.CandidateSearchCriteria;
import com.candidate.command.CandidateQuery.domain.CandidateSearchDocument;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

@Service
public class CandidateSearchService {

    private static final List<String> FULL_TEXT_FIELDS = List.of(
        "fullName",
        "email",
        "phone",
        "location.text",
        "currentTitle",
        "currentCompany",
        "summary",
        "skills"
    );

    private final ElasticsearchOperations elasticsearchOperations;

    public CandidateSearchService(ElasticsearchOperations elasticsearchOperations) {
        this.elasticsearchOperations = elasticsearchOperations;
    }

    public Page<CandidateSearchDocument> search(CandidateSearchCriteria criteria, Pageable pageable) {
        List<Query> mustQueries = new ArrayList<>();
        List<Query> filters = new ArrayList<>();

        if (hasText(criteria.q())) {
            mustQueries.add(Query.of(query -> query.multiMatch(multiMatch -> multiMatch
                .query(criteria.q().trim())
                .fields(FULL_TEXT_FIELDS)
                .fuzziness("AUTO")
            )));
        }

        addIdFilter(filters, criteria.id());
        addContainsFilter(filters, "fullName.keyword", criteria.fullName());
        addContainsFilter(filters, "email", criteria.email());
        addContainsFilter(filters, "phone", criteria.phone());
        addContainsFilter(filters, "location", criteria.location());
        addContainsFilter(filters, "currentTitle.keyword", criteria.currentTitle());
        addContainsFilter(filters, "currentCompany.keyword", criteria.currentCompany());
        addSkillsFilter(filters, criteria.skills());
        addNumberRangeFilter(
            filters,
            "yearsOfExperience",
            criteria.minYearsOfExperience(),
            criteria.maxYearsOfExperience()
        );
        addNumberRangeFilter(
            filters,
            "noticePeriodDays",
            toBigDecimal(criteria.minNoticePeriodDays()),
            toBigDecimal(criteria.maxNoticePeriodDays())
        );
        addNumberRangeFilter(
            filters,
            "expectedSalary",
            criteria.minExpectedSalary(),
            criteria.maxExpectedSalary()
        );
        addContainsFilter(filters, "currency", criteria.currency());
        addTextContainsFilter(filters, "summary", criteria.summary());
        addDateRangeFilter(filters, "createdAt", criteria.createdAtFrom(), criteria.createdAtTo());
        addDateRangeFilter(filters, "updatedAt", criteria.updatedAtFrom(), criteria.updatedAtTo());

        Query query = mustQueries.isEmpty() && filters.isEmpty()
            ? Query.of(root -> root.matchAll(matchAll -> matchAll))
            : Query.of(root -> root.bool(bool -> bool.must(mustQueries).filter(filters)));

        SearchHits<CandidateSearchDocument> hits = elasticsearchOperations.search(
            NativeQuery.builder()
                .withQuery(query)
                .withPageable(pageable)
                .build(),
            CandidateSearchDocument.class
        );

        List<CandidateSearchDocument> results = hits.getSearchHits().stream()
            .map(hit -> hit.getContent())
            .toList();
        return new PageImpl<>(results, pageable, hits.getTotalHits());
    }

    private void addContainsFilter(List<Query> filters, String field, String value) {
        if (hasText(value)) {
            filters.add(wildcardQuery(field, value));
        }
    }

    private void addTextContainsFilter(List<Query> filters, String field, String value) {
        if (hasText(value)) {
            Query allWords = Query.of(query -> query.match(match -> match
                .field(field)
                .query(value.trim())
                .operator(Operator.And)
            ));
            Query partialWord = wildcardQuery(field, value);
            filters.add(Query.of(query -> query.bool(bool -> bool
                .should(allWords, partialWord)
                .minimumShouldMatch("1")
            )));
        }
    }

    private void addSkillsFilter(List<Query> filters, List<String> requestedSkills) {
        if (requestedSkills == null) {
            return;
        }

        List<Query> skillQueries = requestedSkills.stream()
            .filter(CandidateSearchService::hasText)
            .map(String::trim)
            .distinct()
            .map(skill -> wildcardQuery("skills", skill))
            .toList();
        if (!skillQueries.isEmpty()) {
            filters.add(Query.of(query -> query.bool(bool -> bool
                .should(skillQueries)
                .minimumShouldMatch("1")
            )));
        }
    }

    private void addIdFilter(List<Query> filters, String id) {
        if (hasText(id)) {
            filters.add(Query.of(query -> query.ids(ids -> ids.values(List.of(id.trim())))));
        }
    }

    private Query wildcardQuery(String field, String value) {
        String literal = value.trim()
            .replace("\\", "\\\\")
            .replace("*", "\\*")
            .replace("?", "\\?");
        return Query.of(query -> query.wildcard(wildcard -> wildcard
            .field(field)
            .value("*" + literal + "*")
            .caseInsensitive(true)
        ));
    }

    private void addNumberRangeFilter(
        List<Query> filters,
        String field,
        BigDecimal lowerBound,
        BigDecimal upperBound
    ) {
        if (lowerBound == null && upperBound == null) {
            return;
        }

        filters.add(Query.of(query -> query.range(range -> range.number(numberRange -> {
            numberRange.field(field);
            if (lowerBound != null) {
                numberRange.gte(lowerBound.doubleValue());
            }
            if (upperBound != null) {
                numberRange.lte(upperBound.doubleValue());
            }
            return numberRange;
        }))));
    }

    private void addDateRangeFilter(List<Query> filters, String field, Instant from, Instant to) {
        if (from == null && to == null) {
            return;
        }

        filters.add(Query.of(query -> query.range(range -> range.date(dateRange -> {
            dateRange.field(field);
            if (from != null) {
                dateRange.gte(from.toString());
            }
            if (to != null) {
                dateRange.lte(to.toString());
            }
            return dateRange;
        }))));
    }

    private BigDecimal toBigDecimal(Integer value) {
        return value == null ? null : BigDecimal.valueOf(value);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
