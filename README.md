# Jira-Confluence Workflow Automation Service

A Spring Boot microservice that automates Jira issue tracking and Confluence page generation via Atlassian REST APIs.

## Features

- Create and manage Jira issues
- Generate Confluence documentation pages
- Automated workflow execution (create issue + documentation)
- Docker containerization
- Jenkins CI/CD pipeline

## Setup

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker (optional)

### Configuration

1. Copy `.env.example` to `.env` and fill in your Atlassian credentials:
```bash
cp .env.example .env
```

2. Update `application.properties` with your Atlassian domain:
```properties
jira.base-url=https://your-domain.atlassian.net
confluence.base-url=https://your-domain.atlassian.net/wiki
```

### Running Locally

```bash
mvn spring-boot:run
```

### Running with Docker

```bash
docker-compose up --build
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/health` | Health check |
| POST | `/api/workflow/execute` | Execute full workflow |
| POST | `/api/jira/issues` | Create Jira issue |
| GET | `/api/jira/issues/{key}` | Get Jira issue |
| POST | `/api/confluence/pages` | Create Confluence page |
| GET | `/api/confluence/pages/{id}` | Get Confluence page |

## Example Request

```bash
curl -X POST http://localhost:8080/api/workflow/execute \
  -H "Content-Type: application/json" \
  -d '{
    "projectKey": "PROJ",
    "spaceKey": "DOCS",
    "summary": "New Feature Implementation",
    "description": "Implement user authentication",
    "issueType": "Task",
    "createDocumentation": true
  }'
```
