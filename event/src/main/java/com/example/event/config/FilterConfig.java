package com.example.event.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {
    @Bean
    public FilterRegistrationBean<RateLimitingFilter> rateLimitingFilter() {
        FilterRegistrationBean<RateLimitingFilter> registrationBean = new FilterRegistrationBean<>();

        RateLimitingFilter rateLimitingFilter = new RateLimitingFilter();
        registrationBean.setFilter(rateLimitingFilter);

        // Apply rate limiting only to booking-related endpoints
        registrationBean.addUrlPatterns(
                "/api/events/book",
                "/api/events/cancel"
        );

        registrationBean.setOrder(1); // Ensure it runs early in the chain
        return registrationBean;
    }
}
