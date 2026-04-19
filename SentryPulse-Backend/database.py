import os

import certifi
from dotenv import load_dotenv
from motor.motor_asyncio import AsyncIOMotorClient

load_dotenv()

MONGODB_URL = os.getenv("MONGODB_URL")

client = None
db = None

alerts = None
servers = None
logs = None
pipeline_runs = None
docker_scans = None
gemini_cache = None


async def connect_to_mongo():
    global client, db, alerts, servers, logs, pipeline_runs, docker_scans, gemini_cache

    if not MONGODB_URL:
        raise ValueError("MONGODB_URL is not set")

    client = AsyncIOMotorClient(MONGODB_URL, tlsCAFile=certifi.where())
    await client.admin.command("ping")

    db = client.get_database("sentrypulse")
    alerts = db["alerts"]
    servers = db["servers"]
    logs = db["logs"]
    pipeline_runs = db["pipeline_runs"]
    docker_scans = db["docker_scans"]
    gemini_cache = db["gemini_cache"]


async def close_mongo_connection():
    global client

    if client is not None:
        client.close()
        client = None
