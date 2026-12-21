package ch.bpm.workflow.example;

import ch.bpm.workflow.example.ldap.PersonService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.operaton.bpm.engine.ProcessEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.ComposeContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.io.File;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
@ActiveProfiles(value = "local")
@TestPropertySource(
        properties = { "operaton.bpm.job-execution.enabled=false", "operaton.bpm.client.disable-auto-fetching=true",
                "spring.datasource.hikari.jdbc-url=jdbc:h2:mem:TestApplicationLocalIT" })
@Testcontainers
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@Slf4j
class TestApplicationLocalIT {

    private static final String LDAP_SERVICE = "ldap";

    private static final int LDAP_PORT = 389;

    @Container
    static final ComposeContainer COMPOSE_CONTAINER = new ComposeContainer("TestApplicationLocalIT",
            new File("compose.yaml"))
        .withExposedService(LDAP_SERVICE, LDAP_PORT, Wait.forHealthcheck());

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.ldap.url", TestApplicationLocalIT::ldapUrl);
        registry.add("camunda-ldap-plugin.url", TestApplicationLocalIT::ldapUrl);
    }

    private static String ldapUrl() {
        return "ldap://" + COMPOSE_CONTAINER.getServiceHost(LDAP_SERVICE, LDAP_PORT) + ":"
                + COMPOSE_CONTAINER.getServicePort(LDAP_SERVICE, LDAP_PORT);
    }

    @Autowired
    ProcessEngine processEngine;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private PersonService personService;

    @Test
    void contextLoads() {
        log.info("Testing Spring 6 Application {}", applicationContext.getApplicationName());
        log.info("### ProcessEngine started: {}", processEngine.getName());
        assertAll(() -> assertNotNull(applicationContext), () -> assertEquals("default", processEngine.getName()),
                () -> assertThat(personService.getAllPersons()).hasSize(4));
    }

}
