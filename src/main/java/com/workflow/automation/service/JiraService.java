package com.workflow.automation.service;

import com.workflow.automation.model.JiraIssue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class JiraService {

    private final WebClient jiraWebClient;

    public JiraIssue createIssue(JiraIssue issue) {
        log.info("Creating Jira issue: {}", issue.getSummary());

        Map<String, Object> payload = buildIssuePayload(issue);

        Map<String, Object> response = jiraWebClient.post()
                .uri("/rest/api/3/issue")
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        String issueKey = (String) response.get("key");
        issue.setKey(issueKey);
        log.info("Created Jira issue: {}", issueKey);

        return issue;
    }

    public JiraIssue getIssue(String issueKey) {
        log.info("Fetching Jira issue: {}", issueKey);

        Map<String, Object> response = jiraWebClient.get()
                .uri("/rest/api/3/issue/{issueKey}", issueKey)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        return mapResponseToIssue(response);
    }

    public JiraIssue updateIssueStatus(String issueKey, String transitionId) {
        log.info("Updating issue {} status", issueKey);

        Map<String, Object> payload = Map.of(
                "transition", Map.of("id", transitionId)
        );

        jiraWebClient.post()
                .uri("/rest/api/3/issue/{issueKey}/transitions", issueKey)
                .bodyValue(payload)
                .retrieve()
                .toBodilessEntity()
                .block();

        return getIssue(issueKey);
    }

    private Map<String, Object> buildIssuePayload(JiraIssue issue) {
        Map<String, Object> fields = new HashMap<>();
        fields.put("project", Map.of("key", issue.getProjectKey()));
        fields.put("summary", issue.getSummary());
        fields.put("issuetype", Map.of("name",
                issue.getIssueType() != null ? issue.getIssueType() : "Task"));

        if (issue.getDescription() != null) {
            fields.put("description", Map.of(
                    "type", "doc",
                    "version", 1,
                    "content", java.util.List.of(Map.of(
                            "type", "paragraph",
                            "content", java.util.List.of(Map.of(
                                    "type", "text",
                                    "text", issue.getDescription()
                            ))
                    ))
            ));
        }

        return Map.of("fields", fields);
    }

    private JiraIssue mapResponseToIssue(Map<String, Object> response) {
        Map<String, Object> fields = (Map<String, Object>) response.get("fields");

        return JiraIssue.builder()
                .key((String) response.get("key"))
                .summary((String) fields.get("summary"))
                .status(getNestedValue(fields, "status", "name"))
                .issueType(getNestedValue(fields, "issuetype", "name"))
                .priority(getNestedValue(fields, "priority", "name"))
                .build();
    }

    private String getNestedValue(Map<String, Object> map, String key, String nestedKey) {
        Map<String, Object> nested = (Map<String, Object>) map.get(key);
        return nested != null ? (String) nested.get(nestedKey) : null;
    }
}
