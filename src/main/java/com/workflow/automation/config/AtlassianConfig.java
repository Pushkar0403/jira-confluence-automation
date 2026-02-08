package com.workflow.automation.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Base64;

@Configuration
public class AtlassianConfig {

    @Value("${jira.base-url}")
    private String jiraBaseUrl;

    @Value("${jira.username}")
    private String jiraUsername;

    @Value("${jira.api-token}")
    private String jiraApiToken;

    @Value("${confluence.base-url}")
    private String confluenceBaseUrl;

    @Value("${confluence.username}")
    private String confluenceUsername;

    @Value("${confluence.api-token}")
    private String confluenceApiToken;

    @Bean
    public WebClient jiraWebClient() {
        String auth = Base64.getEncoder()
                .encodeToString((jiraUsername + ":" + jiraApiToken).getBytes());

        return WebClient.builder()
                .baseUrl(jiraBaseUrl)
                .defaultHeader("Authorization", "Basic " + auth)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Bean
    public WebClient confluenceWebClient() {
        String auth = Base64.getEncoder()
                .encodeToString((confluenceUsername + ":" + confluenceApiToken).getBytes());

        return WebClient.builder()
                .baseUrl(confluenceBaseUrl)
                .defaultHeader("Authorization", "Basic " + auth)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}
