from __future__ import annotations

from fastapi import APIRouter, File, HTTPException, UploadFile

from app.core.settings import settings
from app.services.fb2_extract import extract_from_fb2_bytes
from app.services.pdf_extract import extract_from_pdf_bytes

router = APIRouter()


def _is_pdf(file: UploadFile) -> bool:
    ct = (file.content_type or "").lower()
    name = (file.filename or "").lower()
    return ct in {"application/pdf", "application/x-pdf"} or name.endswith(".pdf")


def _is_fb2(file: UploadFile) -> bool:
    # SAF/clients may send application/octet-stream; allow by extension.
    ct = (file.content_type or "").lower()
    name = (file.filename or "").lower()
    return (
        ct in {"application/xml", "text/xml", "application/x-fb2+xml", "application/octet-stream"}
        and name.endswith(".fb2")
    ) or name.endswith(".fb2")


@router.post("/extract")
async def extract(file: UploadFile = File(...)):
    raw = await file.read()

    if len(raw) == 0:
        raise HTTPException(status_code=400, detail="Empty file")

    # size guard (shared)
    if len(raw) > settings.MAX_PDF_BYTES:
        raise HTTPException(status_code=413, detail=f"File too large (limit {settings.MAX_PDF_BYTES} bytes)")

    try:
        if _is_pdf(file):
            result = extract_from_pdf_bytes(
                raw,
                filename=file.filename or "",
                max_pages=settings.MAX_PAGES,
                chunk_chars=settings.CHUNK_CHARS,
                chunk_overlap=settings.CHUNK_OVERLAP,
            )
        elif _is_fb2(file):
            result = extract_from_fb2_bytes(
                raw,
                filename=file.filename or "",
                chunk_chars=settings.CHUNK_CHARS,
                chunk_overlap=settings.CHUNK_OVERLAP,
            )
        else:
            raise HTTPException(status_code=415, detail="Supported formats: .pdf, .fb2")

    except HTTPException:
        raise
    except ValueError as e:
        raise HTTPException(status_code=400, detail=str(e))
    except Exception:
        # Avoid leaking internals
        raise HTTPException(status_code=500, detail="Extraction failed")

    return result
