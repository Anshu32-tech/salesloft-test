import os
import logging
import json
import uuid
from typing import Optional, Dict, Any
from datetime import datetime
import traceback

logger = logging.getLogger(__name__)


class CorrelationIdContext:
    _correlation_id: Optional[str] = None

    @classmethod
    def set_correlation_id(cls, correlation_id: str) -> None:
        cls._correlation_id = correlation_id

    @classmethod
    def get_correlation_id(cls) -> Optional[str]:
        return cls._correlation_id

    @classmethod
    def clear(cls) -> None:
        cls._correlation_id = None

    @classmethod
    def generate_correlation_id(cls) -> str:
        return str(uuid.uuid4())


def extract_correlation_id_from_headers(headers: Dict[str, str]) -> str:
    correlation_id = headers.get("x-correlation-id") or headers.get("X-Correlation-ID")
    if not correlation_id:
        correlation_id = CorrelationIdContext.generate_correlation_id()
        logger.info(f"No correlation ID in request headers, generated new ID: {correlation_id}")
    return correlation_id


class _DefaultCorrelationIdFilter(logging.Filter):
    """Ensures every LogRecord has a correlation_id, even for plain logger.info()
    calls that don't pass one via `extra=`, so the global format string never fails."""

    def filter(self, record: logging.LogRecord) -> bool:
        if not hasattr(record, "correlation_id"):
            record.correlation_id = CorrelationIdContext.get_correlation_id() or "NONE"
        return True


def setup_structured_logging():
    log_level = os.getenv("LOG_LEVEL", "INFO")
    logging.basicConfig(
        level=getattr(logging, log_level),
        format='{"timestamp": "%(asctime)s", "level": "%(levelname)s", "logger": "%(name)s", "message": "%(message)s", "correlation_id": "%(correlation_id)s"}',
        datefmt='%Y-%m-%dT%H:%M:%S'
    )
    # Filters on the root Logger are only checked for records the root logger
    # originates itself, not ones propagated up from child loggers (e.g.
    # logging.getLogger(__name__) in every module). The filter must be on the
    # Handler(s) instead, since every propagated record passes through them.
    root_filter = _DefaultCorrelationIdFilter()
    for handler in logging.getLogger().handlers:
        handler.addFilter(root_filter)


class StructuredLogger:
    def __init__(self, name: str):
        self.logger = logging.getLogger(name)

    def _log(self, level: str, message: str, extra_fields: Optional[Dict[str, Any]] = None):
        correlation_id = CorrelationIdContext.get_correlation_id() or "NONE"
        log_entry = {
            "timestamp": datetime.utcnow().isoformat(),
            "level": level,
            "logger": self.logger.name,
            "message": message,
            "correlation_id": correlation_id
        }
        if extra_fields:
            log_entry.update(extra_fields)
        
        log_message = json.dumps(log_entry)
        
        if level == "INFO":
            self.logger.info(log_message, extra={"correlation_id": correlation_id})
        elif level == "WARNING":
            self.logger.warning(log_message, extra={"correlation_id": correlation_id})
        elif level == "ERROR":
            self.logger.error(log_message, extra={"correlation_id": correlation_id})
        elif level == "DEBUG":
            self.logger.debug(log_message, extra={"correlation_id": correlation_id})

    def info(self, message: str, **kwargs):
        self._log("INFO", message, kwargs)

    def warning(self, message: str, **kwargs):
        self._log("WARNING", message, kwargs)

    def error(self, message: str, **kwargs):
        self._log("ERROR", message, kwargs)

    def debug(self, message: str, **kwargs):
        self._log("DEBUG", message, kwargs)


def log_workflow_start(workflow_name: str, input_data: Dict[str, Any]):
    structured_logger = StructuredLogger("workflow")
    correlation_id = CorrelationIdContext.get_correlation_id()
    structured_logger.info(
        f"Workflow started: {workflow_name}",
        workflow_name=workflow_name,
        event="workflow_start",
        correlation_id=correlation_id
    )


def log_workflow_end(workflow_name: str, success: bool, execution_time_ms: float, output_data: Optional[Dict[str, Any]] = None):
    structured_logger = StructuredLogger("workflow")
    correlation_id = CorrelationIdContext.get_correlation_id()
    structured_logger.info(
        f"Workflow ended: {workflow_name}",
        workflow_name=workflow_name,
        event="workflow_end",
        success=success,
        execution_time_ms=execution_time_ms,
        correlation_id=correlation_id
    )


def log_node_transition(node_name: str, execution_time_ms: float, metadata: Optional[Dict[str, Any]] = None):
    structured_logger = StructuredLogger("workflow")
    correlation_id = CorrelationIdContext.get_correlation_id()
    log_data = {
        "node_name": node_name,
        "event": "node_transition",
        "execution_time_ms": execution_time_ms,
        "correlation_id": correlation_id
    }
    if metadata:
        log_data.update(metadata)
    structured_logger.info(
        f"Node transition: {node_name}",
        **log_data
    )


def log_workflow_error(workflow_name: str, error: Exception, error_classification: str):
    structured_logger = StructuredLogger("workflow")
    correlation_id = CorrelationIdContext.get_correlation_id()
    structured_logger.error(
        f"Workflow error: {workflow_name}",
        workflow_name=workflow_name,
        event="workflow_error",
        error_type=type(error).__name__,
        error_message=str(error),
        error_classification=error_classification,
        correlation_id=correlation_id,
        traceback=traceback.format_exc()
    )


def log_llm_call(node_name: str, llm_provider: str, execution_time_ms: float, success: bool, token_count: Optional[int] = None):
    structured_logger = StructuredLogger("workflow")
    correlation_id = CorrelationIdContext.get_correlation_id()
    structured_logger.info(
        f"LLM call in node: {node_name}",
        node_name=node_name,
        event="llm_call",
        llm_provider=llm_provider,
        execution_time_ms=execution_time_ms,
        success=success,
        token_count=token_count,
        correlation_id=correlation_id
    )


def propagate_correlation_id_to_backend(headers: Dict[str, str]) -> Dict[str, str]:
    correlation_id = CorrelationIdContext.get_correlation_id()
    if correlation_id:
        headers["X-Correlation-ID"] = correlation_id
    return headers


def redact_sensitive_data(data: Dict[str, Any]) -> Dict[str, Any]:
    sensitive_keys = ["password", "token", "secret", "api_key", "authorization", "ssn", "credit_card"]
    redacted_data = {}
    for key, value in data.items():
        if any(sensitive_key in key.lower() for sensitive_key in sensitive_keys):
            redacted_data[key] = "***REDACTED***"
        elif isinstance(value, dict):
            redacted_data[key] = redact_sensitive_data(value)
        elif isinstance(value, list):
            redacted_data[key] = [redact_sensitive_data(item) if isinstance(item, dict) else item for item in value]
        else:
            redacted_data[key] = value
    return redacted_data