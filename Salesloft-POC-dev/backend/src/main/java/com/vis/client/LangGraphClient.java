package com.vis.client;

import com.vis.dto.LangGraphAgentRequest;
import com.vis.dto.LangGraphAgentResponse;
import com.vis.exception.AiOrchestrationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Slf4j
@Component
public class LangGraphClient {

    private final RestTemplate restTemplate;
    private final String agentServiceUrl;
    private final int maxRetries;
    private final Duration timeout;

    public LangGraphClient(
            RestTemplate restTemplate,
            @Value("${agent.service.url:http://localhost:8000}") String agentServiceUrl,
            @Value("${agent.service.max-retries:3}") int maxRetries,
            @Value("${agent.service.timeout:300000}") long timeoutMillis) {
        this.restTemplate = restTemplate;
        this.agentServiceUrl = agentServiceUrl;
        this.maxRetries = maxRetries;
        this.timeout = Duration.ofMillis(timeoutMillis);
    }

    public LangGraphAgentResponse invokeRosterGenerationWorkflow(
            LangGraphAgentRequest request,
            String correlationId) {

        String endpoint = agentServiceUrl + "/agents/roster_generation/execute";
        log.info("Invoking LangGraph roster generation workflow [correlationId: {}]", correlationId);

        int attempt = 0;
        Exception lastException = null;

        while (attempt < maxRetries) {
            attempt++;
            try {
                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                headers.set("X-Correlation-ID", correlationId);

                HttpEntity<LangGraphAgentRequest> httpEntity = new HttpEntity<>(request, headers);

                log.debug("Attempt {}/{} to invoke LangGraph [correlationId: {}]", attempt, maxRetries, correlationId);

                ResponseEntity<LangGraphAgentResponse> response = restTemplate.exchange(
                        endpoint,
                        HttpMethod.POST,
                        httpEntity,
                        LangGraphAgentResponse.class);

                if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                    log.info("LangGraph workflow invocation successful [correlationId: {}]", correlationId);
                    return response.getBody();
                } else {
                    throw new AiOrchestrationException(
                            "LangGraph returned unexpected status: " + response.getStatusCode(),
                            correlationId,
                            "agent_error");
                }

            } catch (HttpClientErrorException e) {
                log.error("LangGraph client error (4xx) on attempt {}/{} [correlationId: {}]: {}",
                        attempt, maxRetries, correlationId, e.getMessage());
                throw new AiOrchestrationException(
                        "LangGraph client error: " + e.getMessage(),
                        correlationId,
                        "agent_error",
                        e);

            } catch (HttpServerErrorException e) {
                log.warn("LangGraph server error (5xx) on attempt {}/{} [correlationId: {}]: {}",
                        attempt, maxRetries, correlationId, e.getMessage());
                lastException = e;

                if (attempt < maxRetries) {
                    try {
                        long backoffMillis = (long) Math.pow(2, attempt) * 1000;
                        log.debug("Backing off for {}ms before retry [correlationId: {}]", backoffMillis, correlationId);
                        Thread.sleep(backoffMillis);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new AiOrchestrationException(
                                "Retry interrupted",
                                correlationId,
                                "transient_failure",
                                ie);
                    }
                }

            } catch (ResourceAccessException e) {
                log.warn("LangGraph service unavailable on attempt {}/{} [correlationId: {}]: {}",
                        attempt, maxRetries, correlationId, e.getMessage());
                lastException = e;

                if (attempt < maxRetries) {
                    try {
                        long backoffMillis = (long) Math.pow(2, attempt) * 1000;
                        log.debug("Backing off for {}ms before retry [correlationId: {}]", backoffMillis, correlationId);
                        Thread.sleep(backoffMillis);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new AiOrchestrationException(
                                "Retry interrupted",
                                correlationId,
                                "transient_failure",
                                ie);
                    }
                }

            } catch (Exception e) {
                log.error("Unexpected error invoking LangGraph on attempt {}/{} [correlationId: {}]: {}",
                        attempt, maxRetries, correlationId, e.getMessage(), e);
                lastException = e;

                if (attempt < maxRetries) {
                    try {
                        long backoffMillis = (long) Math.pow(2, attempt) * 1000;
                        Thread.sleep(backoffMillis);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new AiOrchestrationException(
                                "Retry interrupted",
                                correlationId,
                                "transient_failure",
                                ie);
                    }
                }
            }
        }

        log.error("LangGraph invocation failed after {} attempts [correlationId: {}]", maxRetries, correlationId);
        throw new AiOrchestrationException(
                "LangGraph invocation failed after " + maxRetries + " attempts",
                correlationId,
                "transient_failure",
                lastException);
    }
}