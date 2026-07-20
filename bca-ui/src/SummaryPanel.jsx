function FindingList({ title, findings, emptyText }) {
  return (
    <div className="summary-block">
      <h3>{title}</h3>
      {findings.length === 0 ? (
        <p className="summary-empty">{emptyText}</p>
      ) : (
        <ul className="summary-findings">
          {findings.map((f, i) => (
            <li key={i} className={`finding finding-${f.severity.toLowerCase()}`}>
              <span className="finding-tag">{f.severity}</span>
              <span>{f.message}</span>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}

export default function SummaryPanel({ summary, loading, error }) {
  if (loading) return <p className="bca-status">Running validation, reconciliation, and anomaly checks...</p>
  if (error) return <p className="bca-status bca-error">{error}</p>
  if (!summary) return null

  const { findings, stpDecision, auditTrail } = summary

  return (
    <div className="summary-panel">
      <div className={`stp-badge ${stpDecision.eligible ? 'stp-eligible' : 'stp-review'}`}>
        {stpDecision.eligible ? 'Straight-Through Eligible' : 'Manual Review Required'}
      </div>
      <ul className="summary-reasons">
        {stpDecision.reasons.map((r, i) => (
          <li key={i}>{r}</li>
        ))}
      </ul>

      <FindingList title="Validation" findings={findings.validation} emptyText="No completeness issues found." />
      <FindingList title="Cross-Source Reconciliation" findings={findings.reconciliation} emptyText="All cross-source fields agree." />
      <FindingList title="Anomaly Detection" findings={findings.anomalies} emptyText="No anomalies detected." />

      <div className="summary-block">
        <h3>Audit Trail / Data Lineage</h3>
        <table className="audit-table">
          <thead>
            <tr>
              <th>Tab</th>
              <th>Source Service</th>
              <th>Fetched At</th>
              <th>Duration</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            {auditTrail.map((entry, i) => (
              <tr key={i}>
                <td>{entry.tabId}</td>
                <td>{entry.serviceName}</td>
                <td>{new Date(entry.fetchedAt).toLocaleTimeString()}</td>
                <td>{entry.durationMillis} ms</td>
                <td className={entry.status === 'SUCCESS' ? 'status-ok' : 'status-fail'}>{entry.status}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
