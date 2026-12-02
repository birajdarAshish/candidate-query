package com.candidate.command.CandidateQuery.messaging;

import com.candidate.command.CandidateQuery.domain.CandidateSearchDocument;
import com.candidate.command.CandidateQuery.events.CandidateSnapshot;
import com.candidate.command.CandidateQuery.repository.CandidateSearchRepository;
import java.util.Map;
import tools.jackson.core.JacksonException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class CandidateEventListener {

    private final CandidateSearchRepository candidateSearchRepository;
    private final JsonMapper jsonMapper;

    public CandidateEventListener(
        CandidateSearchRepository candidateSearchRepository,
        JsonMapper jsonMapper
    ) {
        this.candidateSearchRepository = candidateSearchRepository;
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = "${candidate.events.query-queue}")
    public void consume(Message message) throws JacksonException {
        Map<String, Object> headers = message.getMessageProperties().getHeaders();
        Object eventTypeHeader = headers.get("eventType");
        if (!(eventTypeHeader instanceof String eventType)) {
            throw new IllegalArgumentException("Candidate event is missing its eventType header");
        }

        switch (eventType) {
            case "CANDIDATE_CREATED", "CANDIDATE_UPDATED" -> indexCandidate(message);
            case "CANDIDATE_DELETED" -> deleteCandidate(headers);
            default -> throw new IllegalArgumentException("Unsupported candidate event type: " + eventType);
        }
    }

    private void indexCandidate(Message message) throws JacksonException {
        CandidateSnapshot candidate = jsonMapper.readValue(message.getBody(), CandidateSnapshot.class);
        if (candidate.id() == null) {
            throw new IllegalArgumentException("Candidate event payload is missing its id");
        }

        candidateSearchRepository.save(new CandidateSearchDocument(
            candidate.id().toString(),
            candidate.fullName(),
            candidate.email(),
            candidate.phone(),
            candidate.location(),
            candidate.currentTitle(),
            candidate.currentCompany(),
            candidate.yearsOfExperience(),
            candidate.noticePeriodDays(),
            candidate.expectedSalary(),
            candidate.currency(),
            candidate.summary(),
            candidate.skills(),
            candidate.createdAt(),
            candidate.updatedAt()
        ));
    }

    private void deleteCandidate(Map<String, Object> headers) {
        Object aggregateId = headers.get("aggregateId");
        if (aggregateId == null || aggregateId.toString().isBlank()) {
            throw new IllegalArgumentException("Candidate delete event is missing its aggregateId header");
        }

        candidateSearchRepository.deleteById(aggregateId.toString());
    }
}
