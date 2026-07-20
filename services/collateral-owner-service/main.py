from fastapi import FastAPI

app = FastAPI(title="Collateral Owner Service")

DEFAULT_RECORD = {
    "ownerName": "Northgate Properties Inc.",
    "ownerId": "OWN-77410",
    "ownershipType": "Corporate Entity",
    "ownershipPercentage": "100%",
    "contactEmail": "titles@northgateproperties.example.com",
}


@app.get("/health")
def health():
    return {"status": "up", "service": "collateral-owner-service"}


@app.get("/collateral-owner/{application_id}")
def get_collateral_owner(application_id: str):
    return {"applicationId": application_id, **DEFAULT_RECORD}
