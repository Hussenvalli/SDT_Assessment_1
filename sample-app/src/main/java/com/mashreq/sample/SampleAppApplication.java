/**
 * @author Sudhansu Srivastava
 * @since 1.0.0
 */
package com.mashreq.sample;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class SampleAppApplication {

    private static final Logger log = LoggerFactory.getLogger(SampleAppApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(SampleAppApplication.class, args);
    }
}
