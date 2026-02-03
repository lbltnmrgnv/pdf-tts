from __future__ import annotations

import re
import xml.etree.ElementTree as ET
from typing import Any, Dict

from app.services.chunking import chunk_text
from app.services.text_clean import clean_text


def _strip_ns(tag: str) -> str:
    # "{namespace}tag" -> "tag"
    if tag.startswith("{"):
        return tag.split("}", 1)[1]
    return tag


def _find_first_text(elem: ET.Element | None) -> str:
    if elem is None:
        return ""
    text = " ".join(elem.itertext())
    return re.sub(r"\s+", " ", text).strip()


def _extract_title(root: ET.Element, filename: str) -> str:
    # Prefer <description><title-info><book-title>
    for el in root.iter():
        if _strip_ns(el.tag) == "book-title":
            t = _find_first_text(el)
            if t:
                return t

    # Fallback: first non-empty <title> inside a <section>
    for el in root.iter():
        if _strip_ns(el.tag) == "title":
            t = _find_first_text(el)
            if t:
                return t

    return (filename.rsplit(".", 1)[0] if filename else "") or "Unknown"


def _collect_body_text(root: ET.Element) -> str:
    """Collect readable text from FB2.

    Rules (MVP):
    - include section titles (as standalone paragraphs)
    - include <p> paragraphs, but skip <title><p>...</p></title> duplicates
    """

    out: list[str] = []

    def push(s: str):
        s = re.sub(r"\s+", " ", s).strip()
        if s:
            out.append(s)

    # DFS with parent tag tracking
    stack: list[tuple[ET.Element, str | None]] = [(root, None)]
    while stack:
        el, parent_tag = stack.pop()
        tag = _strip_ns(el.tag)

        if tag == "title":
            t = _find_first_text(el)
            if t:
                push(t)
                out.append("")

        elif tag == "p":
            # Skip title paragraphs: <title><p>Title</p></title>
            if parent_tag != "title":
                p = _find_first_text(el)
                if p:
                    push(p)
                    out.append("")

        # push children in reverse to preserve document order
        children = list(el)
        for child in reversed(children):
            stack.append((child, tag))

    return "\n\n".join(out).strip()


def extract_from_fb2_bytes(
    raw: bytes,
    *,
    filename: str = "",
    chunk_chars: int = 2000,
    chunk_overlap: int = 200,
) -> Dict[str, Any]:
    # FB2 is XML, often UTF-8, sometimes other encodings declared in XML header.
    # ElementTree can parse bytes and respects encoding declaration.
    try:
        root = ET.fromstring(raw)
    except Exception as e:
        raise ValueError("Invalid FB2") from e

    book_title = _extract_title(root, filename)

    body_text_raw = _collect_body_text(root)
    if not body_text_raw.strip():
        raise ValueError("Empty FB2")

    full_text = clean_text(body_text_raw)
    chunks = chunk_text(full_text, chunk_chars=chunk_chars, overlap=chunk_overlap)

    return {
        "bookTitle": book_title,
        "text": full_text,
        "chunks": chunks,
    }
