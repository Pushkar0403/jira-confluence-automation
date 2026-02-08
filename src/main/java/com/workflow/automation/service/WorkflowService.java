package com.workflow.automation.service;

import com.workflow.automation.model.ConfluencePage;
import com.workflow.automation.model.JiraIssue;
import com.workflow.automation.model.WorkflowRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final JiraService jiraService;
    private final ConfluenceService confluenceService;

    public Map<String, Object> executeWorkflow(WorkflowRequest request) {
        log.info("Executing workflow for project: {}", request.getProjectKey());

        Map<String, Object> result = new HashMap<>();

        // Create Jira issue
        JiraIssue issue = JiraIssue.builder()
                .projectKey(request.getProjectKey())
                .summary(request.getSummary())
                .description(request.getDescription())
                .issueType(request.getIssueType() != null ? request.getIssueType() : "Task")
                .build();

        JiraIssue createdIssue = jiraService.createIssue(issue);
        result.put("jiraIssue", createdIssue);

        // Create Confluence documentation if requested
        if (request.isCreateDocumentation()) {
            ConfluencePage page = confluenceService.createDocumentationForIssue(
                    request.getSpaceKey(),
                    createdIssue.getKey(),
                    request.getSummary(),
                    request.getDescription()
            );
            result.put("confluencePage", page);
        }

        log.info("Workflow completed successfully");
        return result;
    }
}
