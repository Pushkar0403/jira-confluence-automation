package com.workflow.automation.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JiraIssue {
    private String key;
    private String projectKey;
    private String summary;
    private String description;
    private String issueType;
    private String priority;
    private String status;
    private String assignee;
}
