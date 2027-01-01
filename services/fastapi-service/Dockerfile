FROM python:3.10-slim

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    HF_HOME=/opt/hf-cache

WORKDIR /app

# Create non-root runtime user and shared HuggingFace cache directory
RUN addgroup --system app \
    && adduser --system --ingroup app --home /home/app app \
    && mkdir -p /opt/hf-cache

# Install locked, hash-verified binary-only Python dependencies
COPY requirements.lock.txt ./
RUN pip install --no-cache-dir --no-deps --only-binary=:all: --require-hashes -r requirements.lock.txt

# Pre-download embedding model into image (avoids ~1GB download on every container start)
RUN python -c "from sentence_transformers import SentenceTransformer; SentenceTransformer('intfloat/multilingual-e5-base')" \
    && chown -R app:app /app /opt/hf-cache

# Copy only runtime source files (avoid recursive COPY . .)
COPY --chown=app:app main.py config.py models.py ./
COPY --chown=app:app routers/ ./routers/
COPY --chown=app:app core/ ./core/
COPY --chown=app:app services/ ./services/
COPY --chown=app:app chatbot/ ./chatbot/
COPY --chown=app:app ai-service/app/__init__.py ./ai-service/app/__init__.py
COPY --chown=app:app ai-service/app/storage/__init__.py ./ai-service/app/storage/__init__.py
COPY --chown=app:app ai-service/app/storage/qdrant_client.py ./ai-service/app/storage/qdrant_client.py

USER app

EXPOSE 8000
CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8000"]
