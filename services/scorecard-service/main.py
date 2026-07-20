from fastapi import FastAPI
from datetime import date

app = FastAPI(title="Scorecard Service")

DEFAULT_RECORD = {
    "overallScore": 742,
    "riskGrade": "BB+",
    "probabilityOfDefault": "1.85%",
    "scoreDate": str(date.today()),
    "modelVersion": "SC-Model-v4.2",
}


@app.get("/health")
def health():
    return {"status": "up", "service": "scorecard-service"}


@app.get("/scorecard/{application_id}")
def get_scorecard(application_id: str):
    return {"applicationId": application_id, **DEFAULT_RECORD}
