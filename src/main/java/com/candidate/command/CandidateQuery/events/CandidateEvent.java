package com.candidate.command.CandidateQuery.events;

import java.time.Instant;
import java.util.UUID;

public record CandidateEvent(
    UUID eventId,
    CandidateEventType eventType,
    int schemaVersion,
    Instant occurredAt,
    UUID candidateId,
    CandidateSnapshot payload
) {
    public static CandidateEvent created(CandidateSnapshot snapshot) {
        Instant now = Instant.now();
        return new CandidateEvent(
            UUID.randomUUID(),
            CandidateEventType.CANDIDATE_CREATED,
            1,
            now,
            snapshot.id(),
            snapshot
        );
    }

    public static CandidateEvent updated(CandidateSnapshot snapshot) {
        Instant now = Instant.now();
        return new CandidateEvent(
            UUID.randomUUID(),
            CandidateEventType.CANDIDATE_UPDATED,
            1,
            now,
            snapshot.id(),
            snapshot
        );
    }

    public static CandidateEvent deleted(UUID candidateId) {
        return new CandidateEvent(
            UUID.randomUUID(),
            CandidateEventType.CANDIDATE_DELETED,
            1,
            Instant.now(),
            candidateId,
            null
        );
    }
}