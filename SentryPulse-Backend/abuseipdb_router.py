import os

import httpx
from dotenv import load_dotenv
from fastapi import APIRouter, Body, Depends, HTTPException

import database
from auth import get_current_user

load_dotenv()

ABUSEIPDB_KEY = os.getenv("ABUSEIPDB_KEY")

router = APIRouter()


@router.post("/security/check-ip")
async def check_ip(
    payload: dict = Body(...),
    current_user: dict = Depends(get_current_user),
):
    ip = payload.get("ip")

    if not ip:
        raise HTTPException(status_code=400, detail="ip is required")

    if not ABUSEIPDB_KEY:
        raise HTTPException(status_code=500, detail="ABUSEIPDB_KEY is not set")

    url = f"https://api.abuseipdb.com/api/v2/check?ipAddress={ip}&maxAgeInDays=90"
    headers = {"Key": ABUSEIPDB_KEY}

    async with httpx.AsyncClient() as client:
        try:
            response = await client.get(url, headers=headers)
        except httpx.HTTPError:
            raise HTTPException(status_code=502, detail="AbuseIPDB request failed")

    if response.status_code == 401:
        raise HTTPException(status_code=401, detail="AbuseIPDB unauthorized")
    if response.status_code == 403:
        raise HTTPException(status_code=403, detail="AbuseIPDB access forbidden")
    if response.status_code == 404:
        raise HTTPException(status_code=404, detail="IP address not found")
    if response.status_code >= 400:
        raise HTTPException(status_code=response.status_code, detail="AbuseIPDB API error")

    data = response.json().get("data", {})
    abuse_score = data.get("abuseConfidenceScore", 0)

    if abuse_score > 50:
        severity = "HIGH"
        if abuse_score > 80:
            severity = "CRITICAL"

        await database.alerts.insert_one(
            {
                "source": "abuseipdb",
                "severity": severity,
                "title": f"Suspicious IP {ip}",
                "description": f"Abuse score: {abuse_score}",
                "timestamp": data.get("lastReportedAt"),
                "resolved": False,
            }
        )

    return {
        "ip": data.get("ipAddress", ip),
        "abuse_score": abuse_score,
        "country": data.get("countryCode"),
        "isp": data.get("isp"),
        "total_reports": data.get("totalReports"),
    }
