package com.rushikesh.knowledge.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Retrieval settings. Keeping these externalised makes it easy to tune
 * recall/precision without rebuilding the application.
 */
@ConfigurationProperties(prefix = "app.rag")
public record RagProperties(
        @DefaultValue("5") int topK,
        @DefaultValue("0.65") double similarityThreshold) {
}
