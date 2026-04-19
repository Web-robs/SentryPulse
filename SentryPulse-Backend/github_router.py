import os

import httpx
from dotenv import load_dotenv
from fastapi import APIRouter, Depends, HTTPException, Query

import database
from auth import get_current_user

load_dotenv()

GITHUB_TOKEN = os.getenv("GITHUB_TOKEN")

router = APIRouter()


@router.get("/github/secrets")
async def get_github_secrets(
    repo: str = Query(...),
    current_user: dict = Depends(get_current_user),
):
    if not GITHUB_TOKEN:
        raise HTTPException(status_code=500, detail="GITHUB_TOKEN is not set")

    try:
        owner, repo_name = repo.split("/", 1)
    except ValueError:
        raise HTTPException(status_code=400, detail="repo must be in owner/repo format")

    url = (
        f"https://api.github.com/repos/{owner}/{repo_name}/secret-scanning/alerts"
    )
    headers = {"Authorization": f"Bearer {GITHUB_TOKEN}"}

    async with httpx.AsyncClient() as client:
        response = await client.get(url, headers=headers)

    if response.status_code == 401:
        raise HTTPException(status_code=401, detail="GitHub API unauthorized")
    if response.status_code == 403:
        raise HTTPException(status_code=403, detail="GitHub API access forbidden")
    if response.status_code == 404:
        raise HTTPException(status_code=404, detail="GitHub repository not found")
    if response.status_code >= 400:
        raise HTTPException(status_code=response.status_code, detail="GitHub API error")

    github_alerts = response.json()
    alerts_to_save = []

    for item in github_alerts:
        alerts_to_save.append(
            {
                "source": "github_secrets",
                "severity": "CRITICAL",
                "title": item.get("secret_type_display_name")
                or item.get("secret_type")
                or item.get("state"),
                "description": item.get("html_url")
                or item.get("resolution")
                or item.get("state"),
                "timestamp": item.get("created_at") or item.get("updated_at"),
                "resolved": False,
            }
        )

    if alerts_to_save:
        await database.alerts.insert_many([dict(a) for a in alerts_to_save])

    return alerts_to_save


@router.get("/github/pipeline")
async def get_github_pipeline(
    repo: str = Query(...),
    current_user: dict = Depends(get_current_user),
):
    if not GITHUB_TOKEN:
        raise HTTPException(status_code=500, detail="GITHUB_TOKEN is not set")

    try:
        owner, repo_name = repo.split("/", 1)
    except ValueError:
        raise HTTPException(status_code=400, detail="repo must be in owner/repo format")

    url = f"https://api.github.com/repos/{owner}/{repo_name}/actions/runs"
    headers = {"Authorization": f"Bearer {GITHUB_TOKEN}"}

    async with httpx.AsyncClient() as client:
        response = await client.get(url, headers=headers)

    if response.status_code == 401:
        raise HTTPException(status_code=401, detail="GitHub API unauthorized")
    if response.status_code == 403:
        raise HTTPException(status_code=403, detail="GitHub API access forbidden")
    if response.status_code == 404:
        raise HTTPException(status_code=404, detail="GitHub repository not found")
    if response.status_code >= 400:
        raise HTTPException(status_code=response.status_code, detail="GitHub API error")

    workflow_runs = response.json().get("workflow_runs", [])[:10]
    runs_to_save = []
    alerts_to_save = []
    runs_to_return = []

    for run in workflow_runs:
        run_data = {
            "id": run.get("id"),
            "name": run.get("name"),
            "status": run.get("status"),
            "conclusion": run.get("conclusion"),
            "created_at": run.get("created_at"),
        }
        runs_to_return.append(run_data)
        runs_to_save.append(
            {
                "repo": repo,
                "workflow_name": run.get("name"),
                "status": run.get("status"),
                "conclusion": run.get("conclusion"),
                "created_at": run.get("created_at"),
            }
        )

        if run.get("conclusion") == "failure":
            alerts_to_save.append(
                {
                    "source": "github_actions",
                    "severity": "HIGH",
                    "title": run.get("name") or run.get("display_title"),
                    "description": run.get("conclusion") or run.get("status"),
                    "timestamp": run.get("created_at"),
                    "resolved": False,
                }
            )

    if runs_to_save:
        await database.pipeline_runs.insert_many([dict(r) for r in runs_to_save])

    if alerts_to_save:
        await database.alerts.insert_many([dict(a) for a in alerts_to_save])

    return runs_to_return
