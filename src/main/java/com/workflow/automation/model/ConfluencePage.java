package com.workflow.automation.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfluencePage {
    private String id;
    private String spaceKey;
    private String title;
    private String content;
    private String parentPageId;
}
