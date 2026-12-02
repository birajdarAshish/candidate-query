package com.candidate.command.CandidateQuery.repository;

import com.candidate.command.CandidateQuery.domain.CandidateSearchDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface CandidateSearchRepository extends ElasticsearchRepository<CandidateSearchDocument, String> {
}
