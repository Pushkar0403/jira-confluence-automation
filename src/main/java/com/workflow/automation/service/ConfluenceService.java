package com.workflow.automation.service;

import com.workflow.automation.model.ConfluencePage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConfluenceService {

    private final WebClient confluenceWebClient;

    public ConfluencePage createPage(ConfluencePage page) {
        log.info("Creating Confluence page: {}", page.getTitle());

        Map<String, Object> payload = buildPagePayload(page);

        Map<String, Object> response = confluenceWebClient.post()
                .uri("/rest/api/content")
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        String pageId = (String) response.get("id");
        page.setId(pageId);
        log.info("Created Confluence page: {} (ID: {})", page.getTitle(), pageId);

        return page;
    }

    public ConfluencePage getPage(String pageId) {
        log.info("Fetching Confluence page: {}", pageId);

        Map<String, Object> response = confluenceWebClient.get()
                .uri("/rest/api/content/{pageId}?expand=body.storage", pageId)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        return mapResponseToPage(response);
    }

    public ConfluencePage updatePage(String pageId, ConfluencePage page, int version) {
        log.info("Updating Confluence page: {}", pageId);

        Map<String, Object> payload = Map.of(
                "type", "page",
                "title", page.getTitle(),
                "version", Map.of("number", version + 1),
                "body", Map.of(
                        "storage", Map.of(
                                "value", page.getContent(),
                                "representation", "storage"
                        )
                )
        );

        Map<String, Object> response = confluenceWebClient.put()
                .uri("/rest/api/content/{pageId}", pageId)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        return mapResponseToPage(response);
    }

    public ConfluencePage createDocumentationForIssue(String spaceKey, String issueKey,
                                                       String summary, String description) {
        String pageContent = buildDocumentationContent(issueKey, summary, description);

        ConfluencePage page = ConfluencePage.builder()
                .spaceKey(spaceKey)
                .title("Documentation: " + issueKey + " - " + summary)
                .content(pageContent)
                .build();

        return createPage(page);
    }

    private Map<String, Object> buildPagePayload(ConfluencePage page) {
        return Map.of(
                "type", "page",
                "title", page.getTitle(),
                "space", Map.of("key", page.getSpaceKey()),
                "body", Map.of(
                        "storage", Map.of(
                                "value", page.getContent(),
                                "representation", "storage"
                        )
                )
        );
    }

    private ConfluencePage mapResponseToPage(Map<String, Object> response) {
        Map<String, Object> space = (Map<String, Object>) response.get("space");
        Map<String, Object> body = (Map<String, Object>) response.get("body");
        String content = "";
        if (body != null) {
            Map<String, Object> storage = (Map<String, Object>) body.get("storage");
            if (storage != null) {
                content = (String) storage.get("value");
            }
        }

        return ConfluencePage.builder()
                .id((String) response.get("id"))
                .title((String) response.get("title"))
                .spaceKey(space != null ? (String) space.get("key") : null)
                .content(content)
                .build();
    }

    private String buildDocumentationContent(String issueKey, String summary, String description) {
        return String.format("""
                <h2>Overview</h2>
                <p><strong>Jira Issue:</strong> %s</p>
                <p><strong>Summary:</strong> %s</p>

                <h2>Description</h2>
                <p>%s</p>

                <h2>Technical Details</h2>
                <p>Add technical documentation here...</p>

                <h2>Implementation Notes</h2>
                <p>Add implementation notes here...</p>
                """, issueKey, summary, description != null ? description : "N/A");
    }
}
