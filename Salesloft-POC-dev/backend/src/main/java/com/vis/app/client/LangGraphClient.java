package com.vis.app.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vis.app.filter.CorrelationIdFilter;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component("appLangGraphClient")
public class LangGraphClient {

    private static final Logger logger = LoggerFactory.getLogger(LangGraphClient.class);
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final MeterRegistry meterRegistry;
    private final String langGraphBaseUrl;

    public LangGraphClient(
            RestTemplate restTemplate,
            ObjectMapper objectMapper,
            MeterRegistry meterRegistry,
            @Value("${agent.service.url:http://localhost:8000}") String langGraphBaseUrl) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.meterRegistry = meterRegistry;
        this.langGraphBaseUrl = langGraphBaseUrl;
    }

    public <T> T invokeAgent(String agentName, Map<String, Object> input, Class<T> responseType) {
        String correlationId = CorrelationIdFilter.getCorrelationId();
        String url = langGraphBaseUrl + "/agents/" + agentName + "/execute";
        
        Timer.Sample sample = Timer.start(meterRegistry);
        
        logger.info("LangGraph invocation start - correlationId: {}, agent: {}, url: {}", 
            correlationId, agentName, url);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Correlation-ID", correlationId);

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(input, headers);

        try {
            ResponseEntity<T> response = restTemplate.exchange(
                url,
                HttpMethod.POST,
                requestEntity,
                responseType
            );

            long executionTime = sample.stop(Timer.builder("langgraph.invocation.duration")
                .description("Time taken for LangGraph agent invocation")
                .tag("agent", agentName)
                .tag("status", "success")
                .register(meterRegistry));

            logger.info("LangGraph invocation success - correlationId: {}, agent: {}, executionTime: {}ms", 
                correlationId, agentName, TimeUnit.NANOSECONDS.toMillis(executionTime));

            return response.getBody();

        } catch (HttpClientErrorException | HttpServerErrorException ex) {
            long executionTime = sample.stop(Timer.builder("langgraph.invocation.duration")
                .description("Time taken for LangGraph agent invocation")
                .tag("agent", agentName)
                .tag("status", "http_error")
                .register(meterRegistry));

            Counter.builder("langgraph.invocation.failure")
                .description("LangGraph invocation failures")
                .tag("agent", agentName)
                .tag("error_type", "http_error")
                .tag("status_code", String.valueOf(ex.getStatusCode().value()))
                .register(meterRegistry)
                .increment();

            logger.error("LangGraph invocation HTTP error - correlationId: {}, agent: {}, statusCode: {}, executionTime: {}ms", 
                correlationId, agentName, ex.getStatusCode().value(), TimeUnit.NANOSECONDS.toMillis(executionTime));

            throw new LangGraphInvocationException(
                "LangGraph agent invocation failed: " + agentName, 
                ex, 
                correlationId
            );

        } catch (ResourceAccessException ex) {
            long executionTime = sample.stop(Timer.builder("langgraph.invocation.duration")
                .description("Time taken for LangGraph agent invocation")
                .tag("agent", agentName)
                .tag("status", "timeout")
                .register(meterRegistry));

            Counter.builder("langgraph.invocation.failure")
                .description("LangGraph invocation failures")
                .tag("agent", agentName)
                .tag("error_type", "timeout")
                .register(meterRegistry)
                .increment();

            logger.error("LangGraph invocation timeout - correlationId: {}, agent: {}, executionTime: {}ms", 
                correlationId, agentName, TimeUnit.NANOSECONDS.toMillis(executionTime));

            throw new LangGraphInvocationException(
                "LangGraph agent invocation timeout: " + agentName, 
                ex, 
                correlationId
            );

        } catch (Exception ex) {
            long executionTime = sample.stop(Timer.builder("langgraph.invocation.duration")
                .description("Time taken for LangGraph agent invocation")
                .tag("agent", agentName)
                .tag("status", "error")
                .register(meterRegistry));

            Counter.builder("langgraph.invocation.failure")
                .description("LangGraph invocation failures")
                .tag("agent", agentName)
                .tag("error_type", "unexpected")
                .register(meterRegistry)
                .increment();

            logger.error("LangGraph invocation unexpected error - correlationId: {}, agent: {}, executionTime: {}ms, error: {}", 
                correlationId, agentName, TimeUnit.NANOSECONDS.toMillis(executionTime), ex.getMessage(), ex);

            throw new LangGraphInvocationException(
                "LangGraph agent invocation failed unexpectedly: " + agentName, 
                ex, 
                correlationId
            );
        }
    }

    public static class LangGraphInvocationException extends RuntimeException {
        private final String correlationId;

        public LangGraphInvocationException(String message, Throwable cause, String correlationId) {
            super(message, cause);
            this.correlationId = correlationId;
        }

        public String getCorrelationId() {
            return correlationId;
        }
    }
}