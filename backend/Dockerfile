FROM python:3.12-slim

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1

WORKDIR /app

# System deps (minimal). PyMuPDF wheels usually work without extras.
RUN pip install --no-cache-dir -U pip

COPY requirements.txt /app/requirements.txt
RUN pip install --no-cache-dir -r /app/requirements.txt

COPY app /app/app

EXPOSE 8000

# For production consider: --workers 2..N, timeouts, reverse proxy limits.
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
