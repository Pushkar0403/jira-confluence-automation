package com.workflow.automation;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "jira.base-url=https://test.atlassian.net",
    "jira.username=test",
    "jira.api-token=test",
    "confluence.base-url=https://test.atlassian.net/wiki",
    "confluence.username=test",
    "confluence.api-token=test"
})
class ApplicationTests {

    @Test
    void contextLoads() {
    }
}
