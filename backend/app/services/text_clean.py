from __future__ import annotations

import re


_WS_RE = re.compile(r"[ \t\f\v]+")
_MANY_NL_RE = re.compile(r"\n{3,}")


def normalize_newlines(text: str) -> str:
    text = text.replace("\r\n", "\n").replace("\r", "\n")
    return text


def dehyphenate_linebreaks(text: str) -> str:
    # Join words split at line end: "информа-\nция" -> "информация"
    # Keep hyphen when surrounded by spaces (dash).
    return re.sub(r"(?<!\s)-(\n)(?=\w)", "", text)


def strip_page_artifacts(text: str) -> str:
    # Heuristic: remove lines that are only page numbers or very short separators
    lines = []
    for line in text.split("\n"):
        s = line.strip()
        if not s:
            lines.append("")
            continue
        if re.fullmatch(r"\d{1,4}", s):
            continue
        if re.fullmatch(r"[\-–—_]{3,}", s):
            continue
        lines.append(line)
    return "\n".join(lines)


def collapse_whitespace(text: str) -> str:
    text = _WS_RE.sub(" ", text)
    text = re.sub(r" *\n *", "\n", text)
    text = _MANY_NL_RE.sub("\n\n", text)
    return text.strip()


def clean_text(text: str) -> str:
    text = normalize_newlines(text)
    text = dehyphenate_linebreaks(text)
    text = strip_page_artifacts(text)
    text = collapse_whitespace(text)
    return text
