import os
import logging
import uvicorn
from agents.observability import setup_structured_logging
from agents.api import app

setup_structured_logging()
logger = logging.getLogger(__name__)

if __name__ == "__main__":
    try:
        port = int(os.getenv("AGENT_SERVICE_PORT", "8000"))
        if not 1 <= port <= 65535:
            raise ValueError("port outside TCP range")
    except ValueError:
        logger.warning("Invalid AGENT_SERVICE_PORT; using port 8000")
        port = 8000
    host = os.getenv("AGENT_SERVICE_HOST", "0.0.0.0")
    reload = os.getenv("RELOAD", "false").lower() == "true"

    logger.info(f"Starting Roster Generation Agent API on {host}:{port}")

    uvicorn.run(
        app,
        host=host,
        port=port,
        log_level="info",
        reload=reload
    )
