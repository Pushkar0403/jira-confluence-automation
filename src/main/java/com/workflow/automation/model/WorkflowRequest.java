package com.workflow.automation.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowRequest {
    @NotBlank(message = "Project key is required")
    private String projectKey;

    @NotBlank(message = "Space key is required")
    private String spaceKey;

    @NotBlank(message = "Summary is required")
    private String summary;

    private String description;
    private String issueType;
    private boolean createDocumentation;
}
