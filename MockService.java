package com.mock.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MockService {
    private final Map<String, MockRule> mockRules = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ResourcePatternResolver resourceResolver;
    
    public MockService(ResourcePatternResolver resourceResolver) {
        this.resourceResolver = resourceResolver;
    }
    
    @PostConstruct
    public void loadMocks() {
        try {
            Resource[] resources = resourceResolver.getResources("classpath:mocks/*.json");
            
            for (Resource resource : resources) {
                try (InputStream is = resource.getInputStream()) {
                    String content = StreamUtils.copyToString(is, StandardCharsets.UTF_8);
                    MockRule rule = objectMapper.readValue(content, MockRule.class);
                    String key = rule.getMethod().toUpperCase() + ":" + rule.getPath();
                    mockRules.put(key, rule);
                    System.out.println("Loaded: " + rule.getMethod() + " " + rule.getPath());
                }
            }
            System.out.println("Total " + mockRules.size() + " mock rules loaded");
        } catch (Exception e) {
            System.err.println("Failed to load mocks: " + e.getMessage());
        }
    }
    
    public MockRule findMock(String method, String path) {
        String key = method.toUpperCase() + ":" + path;
        MockRule rule = mockRules.get(key);
        
        if (rule == null) {
            // Try pattern matching for paths like /users/1 -> /users/{id}
            for (Map.Entry<String, MockRule> entry : mockRules.entrySet()) {
                String ruleMethod = entry.getValue().getMethod();
                String rulePath = entry.getValue().getPath();
                
                if (ruleMethod.equalsIgnoreCase(method) && matchesPattern(rulePath, path)) {
                    return entry.getValue();
                }
            }
        }
        return rule;
    }
    
    private boolean matchesPattern(String pattern, String path) {
        String regex = pattern.replaceAll("\\{[^/]+\\}", "[^/]+");
        return path.matches(regex);
    }
}