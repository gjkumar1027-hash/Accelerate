from flask import Flask, jsonify

app = Flask(__name__)

DEFAULT_RECORD = {
    "totalAssets": 24500000,
    "totalLiabilities": 15800000,
    "netWorth": 8700000,
    "statementDate": "2026-03-31",
    "auditStatus": "Audited - Unqualified Opinion",
}


@app.get("/health")
def health():
    return jsonify(status="up", service="balance-sheet-service")


@app.get("/balance-sheet/<application_id>")
def get_balance_sheet(application_id):
    return jsonify(applicationId=application_id, **DEFAULT_RECORD)


if __name__ == "__main__":
    app.run(port=8006)
