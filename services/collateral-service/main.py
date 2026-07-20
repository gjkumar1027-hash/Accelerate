from fastapi import FastAPI

app = FastAPI(title="Collateral Service")

DEFAULT_RECORD = {
    "collateralType": "Commercial Real Estate",
    "collateralValue": 8250000,
    "collateralId": "COL-55821",
    "valuationDate": "2026-05-12",
    "lienPosition": "First Lien",
}


@app.get("/health")
def health():
    return {"status": "up", "service": "collateral-service"}


@app.get("/collateral/{application_id}")
def get_collateral(application_id: str):
    return {"applicationId": application_id, **DEFAULT_RECORD}
