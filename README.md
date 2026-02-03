# PDF → Audio (Android TTS) MVP

Goal: Android app that turns a PDF into an “audiobook” experience.
- Input: PDF
- Backend: extract text + split into chunks
- Android: plays chunks via Android TextToSpeech (RU), saves progress locally (no account)

## Workspace
- `backend/` — text extraction service (HTTP)
- `android/` — Android app (Jetpack Compose)

## MVP scope
- Import PDF (SAF)
- Upload to backend
- Receive `chunks[]`
- Save in Room
- Player: play/pause, speed, resume

## Notes
- First MVP: only text-based PDFs. Scans (image-only) will return an error like `needs_ocr`.
