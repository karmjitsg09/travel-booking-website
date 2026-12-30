package com.makemytrip.demo.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

// Disabled during tests so background timers never race with test mocks.
@Configuration
@Profile("!test")
@EnableScheduling
public class SchedulingConfig {
}
