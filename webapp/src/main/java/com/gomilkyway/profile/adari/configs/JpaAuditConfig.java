package com.gomilkyway.profile.adari.configs;
@org.springframework.context.annotation.Configuration
@org.springframework.data.jpa.repository.config.EnableJpaAuditing(auditorAwareRef="auditAware")
public class JpaAuditConfig {
    @org.springframework.context.annotation.Bean
    org.springframework.data.domain.AuditorAware<String> auditAware() {
        return new com.gomilkyway.profile.adari.audit.AuditAwareImpl();
    }
}
