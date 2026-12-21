package ch.bpm.workflow.example.controller;

import ch.bpm.workflow.example.controller.dto.PingResponse;
import com.google.gson.Gson;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.info.BuildProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@TestPropertySource(
        properties = { "operaton.bpm.job-execution.enabled=false", "operaton.bpm.client.disable-auto-fetching=true",
                "spring.datasource.hikari.jdbc-url=jdbc:h2:mem:PingRestControllerIT" })
@AutoConfigureMockMvc
@ActiveProfiles(value = "local")
@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class PingRestControllerIT {

    private static final String LDAP_SERVICE = "ldap";

    private static final int LDAP_PORT = 389;

    @Container
    static final ComposeContainer COMPOSE_CONTAINER = new ComposeContainer("PingRestControllerIT",
            new File("compose.yaml"))
        .withServices(LDAP_SERVICE)
        .withExposedService(LDAP_SERVICE, LDAP_PORT, Wait.forHealthcheck());

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.ldap.url", PingRestControllerIT::ldapUrl);
        registry.add("camunda-ldap-plugin.url", PingRestControllerIT::ldapUrl);
    }

    private static String ldapUrl() {
        return "ldap://" + COMPOSE_CONTAINER.getServiceHost(LDAP_SERVICE, LDAP_PORT) + ":"
                + COMPOSE_CONTAINER.getServicePort(LDAP_SERVICE, LDAP_PORT);
    }

    @Autowired
    BuildProperties buildProperties;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testGetInfo() throws Exception {
        this.mockMvc
            .perform(get("/restapi/ping")
                .with(SecurityMockMvcRequestPostProcessors.httpBasic("camunda-admin", "camunda-admin-password")))
            // .with(httpBasic("camunda-admin", "camunda-admin-password")))
            .andExpect(status().isOk())
            .andExpect(content().json(new Gson().toJson(createResponse())));
    }

    @Test
    void testGetInfoWithoutCredentials() throws Exception {
        this.mockMvc.perform(get("/restapi/ping").with(SecurityMockMvcRequestPostProcessors.anonymous()))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void testGetInfoWithWrongPassword() throws Exception {
        this.mockMvc.perform(get("/restapi/ping").with(httpBasic("camunda-admin", "wrong-password-here")))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @Disabled("currently disabled. role base authentication is not implemented yet")
    void testGetInfoNotAllowed() throws Exception {
        this.mockMvc.perform(get("/restapi/ping").with(httpBasic("user01", "user01-password")))
            .andExpect(status().isForbidden());
    }

    private PingResponse createResponse() {
        return PingResponse.builder()
            .mavenGroupdId(buildProperties.getGroup())
            .mavenArtifactId(buildProperties.getArtifact())
            .version(buildProperties.getVersion())
            .vendor(buildProperties.get("javaVendor"))
            .mavenTimeStamp(buildProperties.getTime().toString())
            .mavenUser(buildProperties.get("mavenUser"))
            .javaVersion(buildProperties.get("javaVersion"))
            .gitCommitId(buildProperties.get("commit-id"))
            .build();
    }

}
