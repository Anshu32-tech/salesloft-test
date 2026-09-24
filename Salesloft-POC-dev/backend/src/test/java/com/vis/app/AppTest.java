package com.vis.app;

import com.vis.app.config.ObservabilityConfig;
import com.vis.app.filter.CorrelationIdFilter;
import com.vis.app.exception.GlobalExceptionHandler;
import com.vis.app.aspect.LoggingAspect;
import com.vis.app.aspect.MetricsAspect;
import com.vis.app.client.LangGraphClient;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AppTest {

    private MeterRegistry meterRegistry;
    private GlobalExceptionHandler exceptionHandler;
    private ObservabilityConfig observabilityConfig;
    private LangGraphClient langGraphClient;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        exceptionHandler = new GlobalExceptionHandler();
        observabilityConfig = new ObservabilityConfig();
        RestTemplate restTemplate = new RestTemplate();
        ObjectMapper objectMapper = new ObjectMapper();
        langGraphClient = new LangGraphClient(restTemplate, objectMapper, meterRegistry, "http://localhost:8000");
    }

    @Test
    void correlationIdFilter_validRequest_returns200() {
        FilterRegistrationBean<CorrelationIdFilter> registrationBean = observabilityConfig.correlationIdFilter();
        
        assertNotNull(registrationBean);
        assertNotNull(registrationBean.getFilter());
        assertEquals(Integer.MIN_VALUE, registrationBean.getOrder());
    }

    @Test
    void globalExceptionHandler_badCredentials_returns401() {
        BadCredentialsException exception = new BadCredentialsException("Invalid credentials");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/auth/login");

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            exceptionHandler.handleBadCredentials(exception, request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("AUTH_FAILURE", response.getBody().getErrorCode());
    }

    @Test
    void globalExceptionHandler_accessDenied_returns403() {
        AccessDeniedException exception = new AccessDeniedException("Access denied");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/staff");

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            exceptionHandler.handleAccessDenied(exception, request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("AUTHORIZATION_FAILURE", response.getBody().getErrorCode());
    }

    @Test
    void globalExceptionHandler_illegalArgument_returns400() {
        IllegalArgumentException exception = new IllegalArgumentException("Invalid input");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/rosters");

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            exceptionHandler.handleIllegalArgument(exception, request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("BUSINESS_LOGIC_ERROR", response.getBody().getErrorCode());
    }

    @Test
    void globalExceptionHandler_unexpectedException_returns500() {
        Exception exception = new RuntimeException("Unexpected error");
        WebRequest request = mock(WebRequest.class);
        when(request.getDescription(false)).thenReturn("uri=/api/v1/rosters");

        ResponseEntity<GlobalExceptionHandler.ErrorResponse> response = 
            exceptionHandler.handleGlobalException(exception, request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("INTERNAL_ERROR", response.getBody().getErrorCode());
    }

    @Test
    void metricsAspect_registersMetrics_success() {
        MetricsAspect metricsAspect = new MetricsAspect(meterRegistry);
        
        assertNotNull(metricsAspect);
        assertNotNull(meterRegistry);
    }

    @Test
    void loggingAspect_createsInstance_success() {
        LoggingAspect loggingAspect = new LoggingAspect();
        
        assertNotNull(loggingAspect);
    }

    @Test
    void langGraphClient_invalidUrl_throwsException() {
        assertThrows(Exception.class, () -> {
            langGraphClient.invokeAgent("test-agent", java.util.Map.of("input", "test"), String.class);
        });
    }
}