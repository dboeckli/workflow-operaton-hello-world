package ch.bpm.workflow.example.config.security.neo;

import org.operaton.bpm.spring.boot.starter.webapp.filter.SessionCookiePathFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

@Configuration
@ConditionalOnProperty(prefix = "operaton.bpm.webapp.neo", name = "enabled", havingValue = "true")
public class NeoSessionCookiePathConfiguration {

    @Value("${operaton.bpm.webapp.neo.application-path:/neo}")
    private String applicationPath;

    @Value("${server.servlet.session.cookie.name:JSESSIONID}")
    private String sessionCookieName;

    @Bean
    public FilterRegistrationBean<SessionCookiePathFilter> neoSessionCookiePathFilter() {
        String cookiePath = SessionCookiePathFilter.normalizeCookiePath(applicationPath);

        FilterRegistrationBean<SessionCookiePathFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new SessionCookiePathFilter());
        registration.setName("Operaton Neo Session Cookie Path Filter");
        registration.addUrlPatterns((cookiePath + "/*").replaceAll("/+", "/"));
        registration.addInitParameter(SessionCookiePathFilter.PARAM_COOKIE_PATH, cookiePath);
        registration.addInitParameter(SessionCookiePathFilter.PARAM_SESSION_COOKIE_NAME, sessionCookieName);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

}
