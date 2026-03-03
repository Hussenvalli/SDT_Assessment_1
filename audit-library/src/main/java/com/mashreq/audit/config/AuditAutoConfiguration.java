/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit.config;

import com.mashreq.audit.aspect.AuditAspect;
import com.mashreq.audit.client.AuditClient;
import com.mashreq.audit.client.AuditEventPublisher;
import com.mashreq.audit.factory.AuditEventFactory;
import com.mashreq.audit.factory.DefaultAuditEventFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

/**
 * Auto configuration for Audit Library
 * This makes the library plug-and-play.
 */
@AutoConfiguration
@EnableConfigurationProperties(AuditProperties.class)
public class AuditAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    RestTemplate auditRestTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }

    @Bean
    @ConditionalOnMissingBean
    AuditClient auditClient(RestTemplate auditRestTemplate, AuditProperties properties) {
        return new AuditClient(auditRestTemplate, properties);
    }

    @Bean
    @ConditionalOnMissingBean
    AuditEventPublisher auditEventPublisher(AuditClient auditClient) {
        return auditClient;
    }

    @Bean
    @ConditionalOnMissingBean
    AuditEventFactory auditEventFactory() {
        return new DefaultAuditEventFactory();
    }

    @Bean
    @ConditionalOnMissingBean
    AuditAspect auditAspect(AuditEventPublisher auditEventPublisher, AuditEventFactory auditEventFactory) {
        return new AuditAspect(auditEventPublisher, auditEventFactory);
    }
}
