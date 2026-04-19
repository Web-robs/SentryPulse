import asyncio

import httpx
from fastapi import APIRouter, Body, Depends, HTTPException

import database
from auth import get_current_user

router = APIRouter()


@router.post("/scan/dependencies")
async def scan_dependencies(
    payload: dict = Body(...),
    current_user: dict = Depends(get_current_user),
):
    packages = payload.get("packages")

    if not isinstance(packages, list) or len(packages) == 0:
        raise HTTPException(status_code=400, detail="packages must be a non-empty list")

    requests_data = []
    for package in packages:
        requests_data.append(
            {
                "package": {
                    "name": package.get("name"),
                    "ecosystem": package.get("ecosystem"),
                },
                "version": package.get("version"),
            }
        )

    async with httpx.AsyncClient() as client:
        responses = await asyncio.gather(
            *[
                client.post("https://api.osv.dev/v1/query", json=request_data)
                for request_data in requests_data
            ],
            return_exceptions=True,
        )

    vulnerable_packages = []
    alerts_to_save = []

    for package, response in zip(packages, responses):
        if isinstance(response, Exception):
            raise HTTPException(
                status_code=502,
                detail=f"OSV API request failed for {package.get('name')}",
            )

        if response.status_code >= 400:
            raise HTTPException(
                status_code=response.status_code,
                detail=f"OSV API error for {package.get('name')}",
            )

        for vuln in response.json().get("vulns", []):
            score = 0.0
            database_specific = vuln.get("database_specific", {})
            cvss = database_specific.get("cvss") or database_specific.get("cvssV3") or {}
            raw_score = cvss.get("score")

            if raw_score is None:
                for severity in vuln.get("severity", []):
                    severity_score = severity.get("score")
                    if isinstance(severity_score, (int, float)):
                        raw_score = severity_score
                        break
                    if isinstance(severity_score, str):
                        parts = severity_score.replace("/", ":").split(":")
                        for part in parts:
                            try:
                                raw_score = float(part)
                                break
                            except ValueError:
                                continue
                        if raw_score is not None:
                            break

            if raw_score is not None:
                try:
                    score = float(raw_score)
                except (TypeError, ValueError):
                    score = 0.0

            severity = "LOW"
            if score >= 9:
                severity = "CRITICAL"
            elif score >= 7:
                severity = "HIGH"
            elif score >= 4:
                severity = "MEDIUM"

            fixed_version = None
            for affected in vuln.get("affected", []):
                for current_range in affected.get("ranges", []):
                    for event in current_range.get("events", []):
                        if event.get("fixed"):
                            fixed_version = event.get("fixed")
                            break
                    if fixed_version:
                        break
                if fixed_version:
                    break

            cve_id = vuln.get("id")
            for alias in vuln.get("aliases", []):
                if alias.startswith("CVE-"):
                    cve_id = alias
                    break

            vulnerable_packages.append(
                {
                    "name": package.get("name"),
                    "version": package.get("version"),
                    "ecosystem": package.get("ecosystem"),
                    "cve_id": cve_id,
                    "severity": severity,
                    "fixed_version": fixed_version,
                }
            )

            alerts_to_save.append(
                {
                    "source": "osv_scan",
                    "severity": severity,
                    "title": f"{package.get('name')} vulnerability",
                    "description": cve_id,
                    "timestamp": vuln.get("published") or vuln.get("modified"),
                    "resolved": False,
                }
            )

    if alerts_to_save:
        await database.alerts.insert_many(alerts_to_save)

    return vulnerable_packages
