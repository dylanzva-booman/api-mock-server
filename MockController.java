package com.mock.server;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class MockController {
    
    private final MockService mockService;
    
    public MockController(MockService mockService) {
        this.mockService = mockService;
    }
    
    @RequestMapping(value = "/**", method = {RequestMethod.GET, RequestMethod.POST, 
                                              RequestMethod.PUT, RequestMethod.DELETE})
    public ResponseEntity<?> handleRequest(HttpServletRequest request) {
        
        String method = request.getMethod();
        String path = request.getRequestURI();
        
        System.out.println("Request: " + method + " " + path);
        
        MockRule rule = mockService.findMock(method, path);
        
        if (rule == null) {
            return ResponseEntity.notFound().build();
        }
        
        // Simulate delay
        if (rule.getDelayMs() != null && rule.getDelayMs() > 0) {
            try { Thread.sleep(rule.getDelayMs()); } 
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        
        ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(rule.getStatusCode());
        
        // Add headers
        if (rule.getHeaders() != null) {
            for (Map.Entry<String, String> header : rule.getHeaders().entrySet()) {
                responseBuilder.header(header.getKey(), header.getValue());
            }
        }
        
        responseBuilder.header(HttpHeaders.CONTENT_TYPE, "application/json");
        responseBuilder.header("Access-Control-Allow-Origin", "*");
        
        Object body = rule.getResponseBody() != null ? rule.getResponseBody() 
                      : Map.of("message", "Mock response");
        
        return responseBuilder.body(body);
    }
}