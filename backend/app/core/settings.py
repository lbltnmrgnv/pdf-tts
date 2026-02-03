from pydantic import BaseModel


class Settings(BaseModel):
    # Limits
    MAX_PDF_BYTES: int = 20 * 1024 * 1024  # 20MB
    MAX_PAGES: int = 400

    # Chunking
    CHUNK_CHARS: int = 2000
    CHUNK_OVERLAP: int = 200


settings = Settings()
