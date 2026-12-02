package com.candidate.command.CandidateQuery.messaging;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.candidate.command.CandidateQuery.domain.CandidateSearchDocument;
import com.candidate.command.CandidateQuery.repository.CandidateSearchRepository;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

class CandidateEventListenerTest {

    @Test
    void createdEventIndexesCandidateSnapshot() throws JacksonException {
        CandidateSearchRepository repository = mock(CandidateSearchRepository.class);
        CandidateEventListener listener = new CandidateEventListener(repository, JsonMapper.builder().build());
        String candidateId = "a951a2ac-d786-4e8d-a18e-40fbf4d42ed3";
        String payload = """
            {
              "id": "%s",
              "fullName": "Ada Lovelace",
              "email": "ada@example.com",
              "phone": "+1-555-0100",
              "location": "London",
              "currentTitle": "Engineer",
              "currentCompany": "Analytical Engines",
              "yearsOfExperience": 5.5,
              "noticePeriodDays": 30,
              "expectedSalary": 120000,
              "currency": "USD",
              "summary": "Candidate summary",
              "skills": ["Java"],
              "createdAt": null,
              "updatedAt": null
            }
            """.formatted(candidateId);

        listener.consume(message("CANDIDATE_CREATED", candidateId, payload));

        org.mockito.ArgumentCaptor<CandidateSearchDocument> captor =
            org.mockito.ArgumentCaptor.forClass(CandidateSearchDocument.class);
        verify(repository).save(captor.capture());
        CandidateSearchDocument indexed = captor.getValue();
        assertEquals(candidateId, indexed.getId());
        assertEquals("Ada Lovelace", indexed.getFullName());
        assertEquals("+1-555-0100", indexed.getPhone());
        assertEquals("London", indexed.getLocation());
    }

    @Test
    void deletedEventRemovesCandidateByAggregateId() throws JacksonException {
        CandidateSearchRepository repository = mock(CandidateSearchRepository.class);
        CandidateEventListener listener = new CandidateEventListener(repository, JsonMapper.builder().build());
        String candidateId = "a951a2ac-d786-4e8d-a18e-40fbf4d42ed3";

        listener.consume(message("CANDIDATE_DELETED", candidateId, "{\"id\":\"" + candidateId + "\"}"));

        verify(repository).deleteById(candidateId);
    }

    private Message message(String eventType, String aggregateId, String payload) {
        MessageProperties properties = new MessageProperties();
        properties.setHeader("eventType", eventType);
        properties.setHeader("aggregateId", aggregateId);
        return new Message(payload.getBytes(StandardCharsets.UTF_8), properties);
    }
}
