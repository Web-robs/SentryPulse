from fastapi import APIRouter, Depends, Query

import database
from auth import get_current_user

router = APIRouter()


@router.get("/alerts")
async def get_alerts(
    severity: str = Query(None),
    source: str = Query(None),
    resolved: bool = Query(None),
    limit: int = Query(50, ge=1, le=100),
    current_user: dict = Depends(get_current_user),
):
    query = {}

    if severity is not None:
        query["severity"] = severity.upper()
    if source is not None:
        query["source"] = source
    if resolved is not None:
        query["resolved"] = resolved

    cursor = database.alerts.find(query).sort("timestamp", -1).limit(limit)
    alerts = []
    async for doc in cursor:
        doc["_id"] = str(doc["_id"])
        alerts.append(doc)

    return alerts
