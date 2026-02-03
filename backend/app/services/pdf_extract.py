from __future__ import annotations

import io
from typing import Any, Dict, Optional

import fitz  # PyMuPDF

from app.services.chunking import chunk_text
from app.services.text_clean import clean_text


def _guess_title(metadata: Dict[str, Any], cleaned_text: str, filename: str) -> str:
    # 1) PDF metadata
    title = (metadata or {}).get("title") if metadata else None
    if isinstance(title, str) and title.strip():
        return title.strip()

    # 2) First non-empty line in first ~2k chars (RU/EN)
    head = cleaned_text[:2000]
    for line in head.split("\n"):
        s = line.strip(" \t-–—")
        if len(s) >= 6:
            return s

    # 3) Filename fallback
    return (filename.rsplit(".", 1)[0] if filename else "") or "Unknown"


def extract_from_pdf_bytes(
    raw: bytes,
    *,
    filename: str = "",
    max_pages: int = 400,
    chunk_chars: int = 2000,
    chunk_overlap: int = 200,
) -> Dict[str, Any]:
    """Extract text from PDF bytes.

    MVP: handles text PDFs. For scanned PDFs, add OCR later.
    """

    if max_pages <= 0:
        raise ValueError("max_pages must be positive")

    try:
        doc = fitz.open(stream=io.BytesIO(raw), filetype="pdf")
    except Exception as e:
        raise ValueError("Invalid PDF") from e

    page_count = doc.page_count
    if page_count == 0:
        raise ValueError("Empty PDF")
    if page_count > max_pages:
        raise ValueError(f"Too many pages (limit {max_pages})")

    texts = []
    for i in range(page_count):
        page = doc.load_page(i)
        # 'text' is usually best for reading order in PyMuPDF
        texts.append(page.get_text("text"))

    full_text_raw = "\n\n".join(texts)
    full_text = clean_text(full_text_raw)

    metadata = doc.metadata or {}
    book_title = _guess_title(metadata, full_text, filename)

    chunks = chunk_text(full_text, chunk_chars=chunk_chars, overlap=chunk_overlap)

    return {
        "bookTitle": book_title,
        "text": full_text,
        "chunks": chunks,
    }
