from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
import httpx, os
from dotenv import load_dotenv

load_dotenv()

app = FastAPI(title="LPT Gateway")

app.add_middleware(CORSMiddleware, allow_origins=["*"],
                   allow_methods=["*"], allow_headers=["*"])

SPRING = os.getenv("SPRING_BASE", "http://localhost:8081")
NODE   = os.getenv("NODE_BASE",   "http://localhost:5001")

async def fwd(method, url, request=None, params=None, body=None):
    headers = {"Content-Type": "application/json"}
    if request:
        auth = request.headers.get("Authorization")
        if auth:
            headers["Authorization"] = auth
    try:
        async with httpx.AsyncClient(timeout=30) as c:
            fn   = getattr(c, method)
            kwargs = {"headers": headers, "params": params}
            if body is not None:
                kwargs["json"] = body
            resp = await fn(url, **kwargs)
            if not resp.content or resp.status_code == 204:
                return {}
            return resp.json()
    except httpx.ConnectError:
        return JSONResponse(status_code=503,
            content={"error": f"Cannot reach {url}"})
    except Exception as e:
        return JSONResponse(status_code=500,
            content={"error": str(e)})

@app.get("/health")
async def health():
    return {"gateway": "running", "spring": SPRING, "node": NODE}

@app.post("/api/auth/register")
async def register(request: Request):
    return await fwd("post", f"{SPRING}/api/auth/register",
                     body=await request.json())

@app.post("/api/auth/login")
async def login(request: Request):
    return await fwd("post", f"{SPRING}/api/auth/login",
                     body=await request.json())

@app.get("/api/users")
async def get_users(request: Request):
    return await fwd("get", f"{SPRING}/api/users", request=request)

@app.post("/api/users")
async def create_user(request: Request):
    return await fwd("post", f"{SPRING}/api/users",
                     request=request, body=await request.json())

@app.put("/api/users/{uid}")
async def update_user(uid: int, request: Request):
    return await fwd("put", f"{SPRING}/api/users/{uid}",
                     request=request, body=await request.json())

@app.delete("/api/users/{uid}")
async def delete_user(uid: int, request: Request):
    return await fwd("delete", f"{SPRING}/api/users/{uid}", request=request)

@app.get("/api/courses")
async def get_courses(request: Request):
    return await fwd("get", f"{SPRING}/api/courses", request=request)

@app.get("/api/courses/search")
async def search_courses(q: str, request: Request):
    return await fwd("get", f"{SPRING}/api/courses/search",
                     request=request, params={"q": q})

@app.post("/api/courses")
async def create_course(request: Request):
    return await fwd("post", f"{SPRING}/api/courses",
                     request=request, body=await request.json())

@app.put("/api/courses/{cid}")
async def update_course(cid: int, request: Request):
    return await fwd("put", f"{SPRING}/api/courses/{cid}",
                     request=request, body=await request.json())

@app.delete("/api/courses/{cid}")
async def delete_course(cid: int, request: Request):
    return await fwd("delete", f"{SPRING}/api/courses/{cid}", request=request)

@app.get("/api/progress")
async def get_progress(request: Request):
    return await fwd("get", f"{SPRING}/api/progress", request=request)

@app.get("/api/progress/user/{uid}")
async def get_user_progress(uid: int, request: Request):
    return await fwd("get", f"{SPRING}/api/progress/user/{uid}", request=request)

@app.get("/api/progress/user/{uid}/summary")
async def get_summary(uid: int, request: Request):
    return await fwd("get", f"{SPRING}/api/progress/user/{uid}/summary",
                     request=request)

@app.post("/api/progress/enroll")
async def enroll(userId: int, courseId: int, request: Request):
    return await fwd("post", f"{SPRING}/api/progress/enroll",
                     request=request,
                     params={"userId": userId, "courseId": courseId})

@app.put("/api/progress/{pid}")
async def update_progress(pid: int, completedModules: int,
                          score: float, status: str, request: Request):
    return await fwd("put", f"{SPRING}/api/progress/{pid}",
                     request=request,
                     params={"completedModules": completedModules,
                             "score": score, "status": status})

@app.get("/api/logs")
async def get_logs(request: Request, userId: int = None):
    return await fwd("get", f"{NODE}/api/logs",
                     params={"userId": userId} if userId else {})

@app.post("/api/logs")
async def create_log(request: Request):
    return await fwd("post", f"{NODE}/api/logs", body=await request.json())

@app.post("/api/search")
async def semantic_search(request: Request):
    return await fwd("post", f"{NODE}/api/embeddings/search",
                     body=await request.json())

@app.post("/api/embeddings")
async def store_embedding(request: Request):
    return await fwd("post", f"{NODE}/api/embeddings",
                     body=await request.json())

@app.get("/api/activity/user/{uid}")
async def get_activity(uid: int):
    return await fwd("get", f"{NODE}/api/activity/user/{uid}")

@app.post("/api/activity")
async def log_activity(request: Request):
    return await fwd("post", f"{NODE}/api/activity", body=await request.json())

@app.get("/api/dashboard/{uid}")
async def dashboard(uid: int, request: Request):
    auth = request.headers.get("Authorization", "")
    h    = {"Authorization": auth}
    try:
        async with httpx.AsyncClient(timeout=30) as c:
            s = await c.get(f"{SPRING}/api/progress/user/{uid}/summary", headers=h)
            p = await c.get(f"{SPRING}/api/progress/user/{uid}",          headers=h)
            l = await c.get(f"{NODE}/api/logs", params={"userId": uid})
            a = await c.get(f"{NODE}/api/activity/user/{uid}")
        return {
            "summary":     s.json() if s.content else {},
            "progress":    p.json() if p.content else [],
            "recent_logs": (l.json() if l.content else [])[:5],
            "activity":    a.json() if a.content else []
        }
    except Exception as e:
        return {"summary":{},"progress":[],"recent_logs":[],"activity":[]}