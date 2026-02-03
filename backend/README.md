# PDF Extract Backend (MVP)

FastAPI backend for MVP endpoint:

- `POST /extract` (multipart/form-data, field `file`) where file is a PDF
- Response: `{ bookTitle, text, chunks }`

## Run locally

```bash
python -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

## Request example

```bash
curl -sS -X POST http://localhost:8000/extract \
  -F 'file=@./sample.pdf' | jq
```

## Notes
- MVP focuses on **text-based** PDFs. Scanned PDFs (images) will likely return empty/poor text unless OCR is added later.
