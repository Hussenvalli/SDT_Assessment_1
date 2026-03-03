/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.audit;

import com.mashreq.audit.annotation.Auditable;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@SpringBootTest(classes = AuditAspectTest.TestConfig.class)
class AuditAspectTest {

    private static final Logger log = LoggerFactory.getLogger(AuditAspectTest.class);

    @Autowired
    private TestService testService;

    @Test
    void auditableMethod_shouldExecuteWithoutException() {
        assertDoesNotThrow(() -> testService.process());
    }

    @Configuration
    static class TestConfig {

        private static final Logger log = LoggerFactory.getLogger(TestConfig.class);

        @Bean
        TestService testService() {
            return new TestService();
        }
    }

    static class TestService {

        private static final Logger log = LoggerFactory.getLogger(TestService.class);

        @Auditable(action = "TEST_ACTION")
        public void process() {
            log.info("Test method executed");
        }
    }
}
