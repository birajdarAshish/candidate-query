# CandidateQuery

CandidateQuery is the read/search side of the candidate service. It consumes candidate events from RabbitMQ, maintains an Elasticsearch search index, and exposes a paginated REST API to search that index.

## Requirements

- Java 17 or newer
- RabbitMQ reachable over AMQP
- Elasticsearch reachable over HTTP

By default, the application connects to RabbitMQ at `localhost:5672` using `guest` / `guest` and Elasticsearch at `http://localhost:9200`. These defaults can be overridden with environment variables:

| Variable | Default | Description |
| --- | --- | --- |
| `ELASTICSEARCH_URI` | `http://localhost:9200` | Elasticsearch HTTP endpoint |
| `RABBITMQ_HOST` | `localhost` | RabbitMQ host |
| `RABBITMQ_PORT` | `5672` | RabbitMQ AMQP port |
| `RABBITMQ_USERNAME` | `guest` | RabbitMQ username |
| `RABBITMQ_PASSWORD` | `guest` | RabbitMQ password |
| `CANDIDATE_EVENTS_EXCHANGE` | `candidate.events` | Candidate event exchange |
| `CANDIDATE_EVENTS_QUERY_QUEUE` | `candidate.query.search-index` | Durable queue consumed by this service |

Set the connection variables for your local infrastructure before starting the application, if it does not use the defaults.

## Run

From the project directory:

```bash
./mvnw spring-boot:run
```

The HTTP server listens on port `8081` by default. Override it with `SERVER_PORT` if needed.

Check the health endpoint:

```bash
curl http://localhost:8081/actuator/health
```

## Event indexing

Candidate Command publishes outbox events to the direct exchange `candidate.events`. CandidateQuery binds its own durable queue to the `candidate.created`, `candidate.updated`, and `candidate.deleted` routing keys.

- `CANDIDATE_CREATED` and `CANDIDATE_UPDATED` event JSON bodies are saved as documents in the `candidates_v1` Elasticsearch index.
- `CANDIDATE_DELETED` events remove the document using the `aggregateId` message header.
- The event type is read from the `eventType` message header.

The query service updates its own Elasticsearch projection; it does not read candidate records from the command service database.

## Search API

```http
GET http://localhost:8081/api/candidates/search
```

The endpoint queries Elasticsearch and returns a paginated Spring `Page` response. Every supplied filter is combined with AND. String filters use case-insensitive contains matching; `id` is an exact UUID match. If multiple `skills` parameters are supplied, a candidate matching any one of them passes the skills filter.

| Parameter | Meaning | Validation |
| --- | --- | --- |
| `q` | Full-text search across text fields | Up to 5,000 characters |
| `id` | Candidate document ID | UUID format; exact match |
| `fullName` | Candidate name | Up to 150 characters |
| `email` | Email | Up to 150 characters; partial matching |
| `phone` | Phone | Up to 30 characters |
| `location` | Location | Up to 120 characters |
| `currentTitle` | Current title | Up to 120 characters |
| `currentCompany` | Current company | Up to 120 characters |
| `skills` | Skill filter; repeat to match any listed skill | Up to 50 values, each 1–100 characters |
| `minYearsOfExperience`, `maxYearsOfExperience` | Inclusive experience range | Non-negative; up to 3 integer and 1 fractional digit |
| `minNoticePeriodDays`, `maxNoticePeriodDays` | Inclusive notice period range | Non-negative whole numbers |
| `minExpectedSalary`, `maxExpectedSalary` | Inclusive salary range | Non-negative; up to 12 integer and 2 fractional digits |
| `currency` | Currency | Up to 10 characters |
| `summary` | Summary text | Up to 5,000 characters |
| `createdAtFrom`, `createdAtTo` | Inclusive creation-time range | ISO-8601 timestamps |
| `updatedAtFrom`, `updatedAtTo` | Inclusive update-time range | ISO-8601 timestamps |
| `page` | Zero-based page number | Defaults to `0`; non-negative |
| `size` | Results per page | Defaults to `20`; from 1 to 100 |

Range lower bounds cannot be greater than their upper bounds. Invalid query values return HTTP 400.

Example with multiple filters:

```bash
curl --get 'http://localhost:8081/api/candidates/search' \
  --data-urlencode 'q=engineer' \
  --data-urlencode 'location=ondo' \
  --data-urlencode 'skills=ava' \
  --data-urlencode 'minYearsOfExperience=3' \
  --data-urlencode 'maxExpectedSalary=150000' \
  --data-urlencode 'currency=USD' \
  --data-urlencode 'page=0' \
  --data-urlencode 'size=20'
```

`location=ondo` can match “London”, and `skills=ava` can match “Java”. When `skills` is repeated, such as `skills=Java&skills=RabbitMQ`, the candidate must match at least one requested skill.

## Bruno collection

Open the [`bruno/CandidateQuery`](bruno/CandidateQuery) folder as a Bruno collection and select its `Local` environment. It contains health, unfiltered search, text search, and filter search requests, configured for `http://localhost:8081`.

Search results will be present after CandidateQuery has consumed and indexed the corresponding events.

## Tests

Run the unit and application tests with:

```bash
./mvnw test
```
