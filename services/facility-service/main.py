from fastapi import FastAPI

app = FastAPI(title="Facility Service")

DEFAULT_RECORD = {
    "facilityName": "Revolving Credit Facility",
    "facilityAmount": 5000000,
    "facilityType": "Secured",
    "currency": "USD",
    "expiryDate": "2027-06-30",
}


@app.get("/health")
def health():
    return {"status": "up", "service": "facility-service"}


@app.get("/facility/{application_id}")
def get_facility(application_id: str):
    return {"applicationId": application_id, **DEFAULT_RECORD}
