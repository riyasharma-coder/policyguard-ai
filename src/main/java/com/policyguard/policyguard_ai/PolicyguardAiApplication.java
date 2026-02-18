package com.policyguard.policyguard_ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(
		excludeName = {
				"org.springframework.ai.retry.autoconfigure.SpringAiRetryAutoConfiguration"
		}
)
@EnableScheduling
public class PolicyguardAiApplication {

	public static void main(String[] args) {
		SpringApplication.run(PolicyguardAiApplication.class, args);
	}

}
