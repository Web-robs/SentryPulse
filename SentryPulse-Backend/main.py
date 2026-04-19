import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
from slowapi import Limiter, _rate_limit_exceeded_handler
from slowapi.errors import RateLimitExceeded
from slowapi.util import get_remote_address

from abuseipdb_router import router as abuseipdb_router
from alerts_router import router as alerts_router
from auth import router as auth_router
from database import close_mongo_connection, connect_to_mongo
from docker_router import router as docker_router
from gemini_router import router as gemini_router
from github_router import router as github_router
from osv_router import router as osv_router

logger = logging.getLogger(__name__)

limiter = Limiter(key_func=get_remote_address, default_limits=["60/minute"])


@asynccontextmanager
async def lifespan(app: FastAPI):
    try:
        await connect_to_mongo()
        yield
    except Exception:
        logger.exception("Failed to connect to MongoDB")
        raise SystemExit(1)
    finally:
        await close_mongo_connection()


app = FastAPI(lifespan=lifespan)

app.state.limiter = limiter
app.add_exception_handler(RateLimitExceeded, _rate_limit_exceeded_handler)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(auth_router)
app.include_router(alerts_router)
app.include_router(github_router)
app.include_router(osv_router)
app.include_router(abuseipdb_router)
app.include_router(docker_router)
app.include_router(gemini_router)


@app.get("/health")
def health():
    return {"status": "ok", "app": "SentryPulse"}
