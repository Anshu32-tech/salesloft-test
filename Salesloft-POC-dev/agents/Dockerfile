FROM python:3.11-slim

WORKDIR /app

COPY agents/requirements.txt ./agents/requirements.txt

RUN pip install --no-cache-dir -r ./agents/requirements.txt

COPY agents/ ./agents/

ENV PYTHONUNBUFFERED=1
ENV AGENT_SERVICE_PORT=8000
ENV AGENT_SERVICE_HOST=0.0.0.0

RUN useradd --create-home --shell /bin/bash appuser \
    && chown -R appuser:appuser /app
USER appuser

EXPOSE 8000

HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
    CMD python -c "import urllib.request,sys; sys.exit(0) if urllib.request.urlopen('http://localhost:8000/health', timeout=3).status == 200 else sys.exit(1)"

CMD ["python", "-m", "agents.main"]