# CandidateQuery Bruno collection

Open the `bruno/CandidateQuery` folder in Bruno, then select the `Local` environment. The collection targets `http://localhost:8081`.

Requests include the Actuator health check, an unfiltered candidate search, a full-text search, and a filter search. Candidate search supports filters for every indexed candidate field; supplied filters are combined with AND, and string filters use case-insensitive contains matching (`ondo` matches `London`). Edit the Local environment variables to try different terms and filters. Candidate search reads from Elasticsearch, so results appear after candidate events have been consumed and indexed.
