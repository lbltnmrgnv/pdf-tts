from __future__ import annotations

from fastapi import APIRouter, File, HTTPException, UploadFile

from app.core.settings import settings
from app.services.pdf_extract import extract_from_pdf_bytes

router = APIRouter()


@router.post("/extract")
async def extract(file: UploadFile = File(...)):
    # Security / validation
    if file.content_type not in {"application/pdf", "application/x-pdf"}:
        raise HTTPException(status_code=415, detail="Only application/pdf is supported")

    raw = await file.read()

    if len(raw) == 0:
        raise HTTPException(status_code=400, detail="Empty file")

    if len(raw) > settings.MAX_PDF_BYTES:
        raise HTTPException(status_code=413, detail=f"File too large (limit {settings.MAX_PDF_BYTES} bytes)")

    try:
        result = extract_from_pdf_bytes(
            raw,
            filename=file.filename or "",
            max_pages=settings.MAX_PAGES,
            chunk_chars=settings.CHUNK_CHARS,
            chunk_overlap=settings.CHUNK_OVERLAP,
        )
    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))
    except Exception:
        # Avoid leaking internals
        raise HTTPException(status_code=500, detail="Extraction failed")

    return result
