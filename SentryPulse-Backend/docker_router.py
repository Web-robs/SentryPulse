import asyncio
import json
import logging
import os
from datetime import datetime, timezone

from fastapi import APIRouter, Body, Depends, HTTPException

import database
from auth import get_current_user

logger = logging.getLogger(__name__)

router = APIRouter()


@router.post("/docker/scan")
async def scan_docker_image(
    payload: dict = Body(...),
    current_user: dict = Depends(get_current_user),
):
    image = payload.get("image")

    if not image:
        raise HTTPException(status_code=400, detail="image is required")

    trivy_docker_cfg = "/tmp/trivy-docker"
    os.makedirs(trivy_docker_cfg, exist_ok=True)

    try:
        proc = await asyncio.create_subprocess_exec(
            "trivy", "image",
            "--format", "json",
            "--quiet",
            "--skip-db-update",
            "--skip-java-db-update",
            image,
            stdout=asyncio.subprocess.PIPE,
            stderr=asyncio.subprocess.PIPE,
            env={**os.environ, "DOCKER_CONFIG": trivy_docker_cfg},
        )
        stdout, stderr = await asyncio.wait_for(proc.communicate(), timeout=120)
    except FileNotFoundError:
        raise HTTPException(status_code=500, detail="Trivy is not installed on this server")
    except asyncio.TimeoutError:
        proc.kill()
        raise HTTPException(status_code=504, detail="Trivy scan timed out")

    if proc.returncode != 0:
        err = stderr.decode().strip()
        logger.error("Trivy failed (code %s): %s", proc.returncode, err)
        raise HTTPException(status_code=502, detail=f"Trivy scan failed: {err}")

    try:
        trivy_output = json.loads(stdout.decode())
    except json.JSONDecodeError:
        raise HTTPException(status_code=502, detail="Failed to parse Trivy output")

    vulnerabilities = []
    alerts_to_save = []

    for result in trivy_output.get("Results", []):
        for vuln in result.get("Vulnerabilities") or []:
            severity = vuln.get("Severity", "UNKNOWN").upper()
            entry = {
                "vulnerability_id": vuln.get("VulnerabilityID"),
                "package_name": vuln.get("PkgName"),
                "installed_version": vuln.get("InstalledVersion"),
                "fixed_version": vuln.get("FixedVersion"),
                "severity": severity,
                "title": vuln.get("Title") or vuln.get("VulnerabilityID"),
            }
            vulnerabilities.append(entry)

            if severity in ("CRITICAL", "HIGH"):
                alerts_to_save.append(
                    {
                        "source": "trivy",
                        "severity": severity,
                        "title": f"{vuln.get('PkgName')} — {vuln.get('VulnerabilityID')}",
                        "description": vuln.get("Title") or vuln.get("VulnerabilityID"),
                        "timestamp": datetime.now(timezone.utc).isoformat(),
                        "resolved": False,
                    }
                )

    scan_record = {
        "image": image,
        "total": len(vulnerabilities),
        "vulnerabilities": vulnerabilities,
    }
    await database.docker_scans.insert_one(scan_record)

    if alerts_to_save:
        await database.alerts.insert_many(alerts_to_save)

    return {"image": image, "total": len(vulnerabilities), "vulnerabilities": vulnerabilities}
