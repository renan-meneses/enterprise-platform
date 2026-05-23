package com.example.platform.shared.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "initial.admin")
public record AdminProperties(String name, String email, String password) {}
