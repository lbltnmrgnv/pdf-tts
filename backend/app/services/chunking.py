from __future__ import annotations

from typing import List


def chunk_text(text: str, chunk_chars: int = 2000, overlap: int = 200) -> List[str]:
    """Chunk by paragraphs first, then by character window.

    RU-friendly enough for MVP; for better results later: token-based chunking.
    """

    if chunk_chars <= 0:
        raise ValueError("chunk_chars must be positive")
    if overlap < 0:
        raise ValueError("overlap must be non-negative")
    if not text.strip():
        return []

    paragraphs = [p.strip() for p in text.split("\n\n") if p.strip()]

    chunks: List[str] = []
    buf = ""

    def flush():
        nonlocal buf
        if buf.strip():
            chunks.append(buf.strip())
        buf = ""

    for p in paragraphs:
        candidate = (buf + "\n\n" + p).strip() if buf else p
        if len(candidate) <= chunk_chars:
            buf = candidate
            continue

        # buffer too big; flush current and then split long paragraph if needed
        flush()
        if len(p) <= chunk_chars:
            buf = p
            continue

        start = 0
        step = max(1, chunk_chars - overlap)
        while start < len(p):
            part = p[start : start + chunk_chars].strip()
            if part:
                chunks.append(part)
            start += step

    flush()
    return chunks
