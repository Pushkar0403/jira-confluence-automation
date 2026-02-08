package com.workflow.automation.controller;

import com.workflow.automation.model.ConfluencePage;
import com.workflow.automation.model.JiraIssue;
import com.workflow.automation.model.WorkflowRequest;
import com.workflow.automation.service.ConfluenceService;
import com.workflow.automation.service.JiraService;
import com.workflow.automation.service.WorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class WorkflowController {

    private final JiraService jiraService;
    private final ConfluenceService confluenceService;
    private final WorkflowService workflowService;

    // Health check
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }

    // Workflow endpoints
    @PostMapping("/workflow/execute")
    public ResponseEntity<Map<String, Object>> executeWorkflow(
            @Valid @RequestBody WorkflowRequest request) {
        Map<String, Object> result = workflowService.executeWorkflow(request);
        return ResponseEntity.ok(result);
    }

    // Jira endpoints
    @PostMapping("/jira/issues")
    public ResponseEntity<JiraIssue> createIssue(@RequestBody JiraIssue issue) {
        return ResponseEntity.ok(jiraService.createIssue(issue));
    }

    @GetMapping("/jira/issues/{issueKey}")
    public ResponseEntity<JiraIssue> getIssue(@PathVariable String issueKey) {
        return ResponseEntity.ok(jiraService.getIssue(issueKey));
    }

    @PostMapping("/jira/issues/{issueKey}/transition/{transitionId}")
    public ResponseEntity<JiraIssue> transitionIssue(
            @PathVariable String issueKey,
            @PathVariable String transitionId) {
        return ResponseEntity.ok(jiraService.updateIssueStatus(issueKey, transitionId));
    }

    // Confluence endpoints
    @PostMapping("/confluence/pages")
    public ResponseEntity<ConfluencePage> createPage(@RequestBody ConfluencePage page) {
        return ResponseEntity.ok(confluenceService.createPage(page));
    }

    @GetMapping("/confluence/pages/{pageId}")
    public ResponseEntity<ConfluencePage> getPage(@PathVariable String pageId) {
        return ResponseEntity.ok(confluenceService.getPage(pageId));
    }
}
