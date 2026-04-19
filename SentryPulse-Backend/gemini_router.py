import hashlib
import os

import httpx
from dotenv import load_dotenv
from fastapi import APIRouter, Body, Depends, HTTPException

import database
from auth import get_current_user

load_dotenv()

GEMINI_KEY = os.getenv("GEMINI_KEY")

router = APIRouter()

GEMINI_URL = (
    "https://generativelanguage.googleapis.com/v1beta/models/"
    "gemini-2.0-flash:generateContent"
)


def _cache_key(source: str, severity: str, title: str, description: str) -> str:
    raw = f"{source}|{severity}|{title}|{description}"
    return hashlib.sha256(raw.encode()).hexdigest()


@router.post("/ai/remediate")
async def remediate(
    payload: dict = Body(...),
    current_user: dict = Depends(get_current_user),
):
    if not GEMINI_KEY:
        raise HTTPException(status_code=500, detail="GEMINI_KEY is not set")

    source = payload.get("source", "unknown")
    severity = payload.get("severity", "UNKNOWN")
    title = payload.get("title", "")
    description = payload.get("description", "")

    if not title and not description:
        title = "Security Alert"
        description = "No additional details provided."

    cache_key = _cache_key(source, severity, title, description)

    cached = await database.gemini_cache.find_one({"_id": cache_key})
    if cached:
        return {"runbook": cached["runbook"], "cached": True}

    prompt = (
        f"You are a security engineer. Generate a concise, step-by-step remediation "
        f"runbook for the following security alert.\n\n"
        f"Source: {source}\n"
        f"Severity: {severity}\n"
        f"Title: {title}\n"
        f"Details: {description}\n\n"
        f"Provide numbered steps a developer can follow immediately to resolve this issue."
    )

    request_body = {
        "contents": [{"parts": [{"text": prompt}]}]
    }

    async with httpx.AsyncClient(timeout=30) as client:
        try:
            response = await client.post(
                f"{GEMINI_URL}?key={GEMINI_KEY}",
                json=request_body,
            )
        except httpx.HTTPError:
            raise HTTPException(status_code=502, detail="Gemini API request failed")

    if response.status_code == 400:
        raise HTTPException(status_code=400, detail="Invalid request to Gemini API")
    if response.status_code in (401, 403):
        raise HTTPException(status_code=401, detail="Gemini API key invalid or unauthorized")
    if response.status_code == 429:
        raise HTTPException(status_code=429, detail="Gemini API quota exceeded. Check your Google AI billing.")
    if response.status_code >= 400:
        raise HTTPException(status_code=502, detail=f"Gemini API error: {response.status_code}")

    candidates = response.json().get("candidates", [])
    if not candidates:
        raise HTTPException(status_code=502, detail="Gemini returned no response")

    runbook = (
        candidates[0]
        .get("content", {})
        .get("parts", [{}])[0]
        .get("text", "")
    )

    await database.gemini_cache.insert_one({
        "_id": cache_key,
        "source": source,
        "severity": severity,
        "title": title,
        "runbook": runbook,
    })

    return {"runbook": runbook, "cached": False}
