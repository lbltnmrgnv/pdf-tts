from fastapi import FastAPI

from app.api.extract import router as extract_router


def create_app() -> FastAPI:
    app = FastAPI(title="pdf-tts-backend", version="0.1.0")

    @app.get("/health")
    def health():
        return {"ok": True}

    app.include_router(extract_router)
    return app


app = create_app()
