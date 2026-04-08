package com.mock.server;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MockRule {
    private String method;
    private String path;
    private Integer statusCode = 200;
    private Map<String, String> headers;
    private Object responseBody;
    private Integer delayMs = 0;
    
    public MockRule() {}
    
    // Getters
    public String getMethod() { return method; }
    public String getPath() { return path; }
    public Integer getStatusCode() { return statusCode; }
    public Map<String, String> getHeaders() { return headers; }
    public Object getResponseBody() { return responseBody; }
    public Integer getDelayMs() { return delayMs; }
    
    // Setters
    public void setMethod(String method) { this.method = method; }
    public void setPath(String path) { this.path = path; }
    public void setStatusCode(Integer statusCode) { this.statusCode = statusCode; }
    public void setHeaders(Map<String, String> headers) { this.headers = headers; }
    public void setResponseBody(Object responseBody) { this.responseBody = responseBody; }
    public void setDelayMs(Integer delayMs) { this.delayMs = delayMs; }
}