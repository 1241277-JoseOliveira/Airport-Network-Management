package eapli.exemplo.app.web.config;

import eapli.exemplo.infrastructure.persistence.PersistenceContext;
import eapli.exemplo.usermanagement.domain.ExemploPasswordPolicy;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.infrastructure.authz.domain.model.PlainTextEncoder;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EapliBootstrapConfig {

    @PostConstruct
    public void configureAuthz() {
        AuthzRegistry.configure(
                PersistenceContext.repositories().users(),
                new ExemploPasswordPolicy(),
                new PlainTextEncoder());
    }
}
