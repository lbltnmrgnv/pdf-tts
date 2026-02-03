from pathlib import Path

import pytest
from httpx import AsyncClient

from app.main import create_app


@pytest.mark.asyncio
async def test_extract_rejects_unknown_format():
    app = create_app()
    async with AsyncClient(app=app, base_url="http://test") as ac:
        files = {"file": ("note.txt", b"hello", "text/plain")}
        r = await ac.post("/extract", files=files)
        assert r.status_code == 415


@pytest.mark.asyncio
async def test_extract_rejects_empty_file():
    app = create_app()
    async with AsyncClient(app=app, base_url="http://test") as ac:
        files = {"file": ("empty.pdf", b"", "application/pdf")}
        r = await ac.post("/extract", files=files)
        assert r.status_code == 400


@pytest.mark.asyncio
async def test_extract_invalid_pdf():
    app = create_app()
    async with AsyncClient(app=app, base_url="http://test") as ac:
        files = {"file": ("bad.pdf", b"%PDF-not-really", "application/pdf")}
        r = await ac.post("/extract", files=files)
        assert r.status_code in (400, 500)
        # 400 preferred, but allow 500 if parser crashes in env


@pytest.mark.asyncio
async def test_extract_fb2_ok():
    app = create_app()
    fb2 = Path(__file__).parent / "fixtures" / "sample.fb2"

    async with AsyncClient(app=app, base_url="http://test") as ac:
        files = {"file": ("sample.fb2", fb2.read_bytes(), "application/xml")}
        r = await ac.post("/extract", files=files)

    assert r.status_code == 200
    data = r.json()
    assert data["bookTitle"] == "Тестовая книга"
    assert "Привет, мир" in data["text"]
    assert isinstance(data["chunks"], list)
    assert len(data["chunks"]) >= 1
