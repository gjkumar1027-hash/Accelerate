from fastapi import FastAPI

app = FastAPI(title="Cobower Service")

DEFAULT_RECORD = {
    "cobowerName": "Meridian Holdings LLC",
    "cobowerId": "COB-10293",
    "relationshipType": "Parent Guarantor",
    "ownershipPercentage": "35%",
    "creditScore": 701,
}


@app.get("/health")
def health():
    return {"status": "up", "service": "cobower-service"}


@app.get("/cobower/{application_id}")
def get_cobower(application_id: str):
    return {"applicationId": application_id, **DEFAULT_RECORD}
