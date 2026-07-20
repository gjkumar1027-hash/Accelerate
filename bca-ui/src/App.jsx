import { useEffect, useState } from 'react'
import SummaryPanel from './SummaryPanel'
import './App.css'

const WRAPPER_BASE_URL = 'http://localhost:9090'
const SUMMARY_TAB_ID = 'summary'

function formatLabel(key) {
  return key
    .replace(/([a-z])([A-Z])/g, '$1 $2')
    .replace(/^./, (c) => c.toUpperCase())
}

function App() {
  const [applicationId, setApplicationId] = useState('DEMO123')
  const [tabs, setTabs] = useState([])
  const [activeTab, setActiveTab] = useState(null)
  const [fields, setFields] = useState({})
  const [loadingTabs, setLoadingTabs] = useState(true)
  const [loadingFields, setLoadingFields] = useState(false)
  const [error, setError] = useState(null)
  const [summary, setSummary] = useState(null)
  const [loadingSummary, setLoadingSummary] = useState(false)
  const [summaryError, setSummaryError] = useState(null)

  useEffect(() => {
    let cancelled = false
    setLoadingTabs(true)
    fetch(`${WRAPPER_BASE_URL}/api/bca/tabs`)
      .then((res) => {
        if (!res.ok) throw new Error(`Failed to load tabs (${res.status})`)
        return res.json()
      })
      .then((data) => {
        if (cancelled) return
        setTabs(data)
        setActiveTab((current) => current ?? data[0]?.tabId ?? null)
        setError(null)
      })
      .catch((err) => !cancelled && setError(err.message))
      .finally(() => !cancelled && setLoadingTabs(false))
    return () => {
      cancelled = true
    }
  }, [])

  useEffect(() => {
    if (!activeTab || activeTab === SUMMARY_TAB_ID) return
    let cancelled = false
    setLoadingFields(true)
    fetch(`${WRAPPER_BASE_URL}/api/bca/${activeTab}?applicationId=${encodeURIComponent(applicationId)}`)
      .then((res) => {
        if (!res.ok) throw new Error(`Failed to load ${activeTab} data (${res.status})`)
        return res.json()
      })
      .then((data) => {
        if (cancelled) return
        setFields(data.fields || {})
        setError(null)
      })
      .catch((err) => !cancelled && setError(err.message))
      .finally(() => !cancelled && setLoadingFields(false))
    return () => {
      cancelled = true
    }
  }, [activeTab, applicationId])

  useEffect(() => {
    if (activeTab !== SUMMARY_TAB_ID) return
    let cancelled = false
    setLoadingSummary(true)
    fetch(`${WRAPPER_BASE_URL}/api/bca/${encodeURIComponent(applicationId)}/summary`)
      .then((res) => {
        if (!res.ok) throw new Error(`Failed to load summary (${res.status})`)
        return res.json()
      })
      .then((data) => {
        if (cancelled) return
        setSummary(data)
        setSummaryError(null)
      })
      .catch((err) => !cancelled && setSummaryError(err.message))
      .finally(() => !cancelled && setLoadingSummary(false))
    return () => {
      cancelled = true
    }
  }, [activeTab, applicationId])

  const handleFieldChange = (key, value) => {
    setFields((prev) => ({ ...prev, [key]: value }))
  }

  const allTabs = [...tabs, { tabId: SUMMARY_TAB_ID, label: 'Application Summary' }]
  const currentTab = allTabs.find((tab) => tab.tabId === activeTab)
  const isSummaryTab = activeTab === SUMMARY_TAB_ID

  return (
    <div className="bca-app">
      <header className="bca-header">
        <h1>Business Credit Application</h1>
        <div className="bca-app-id">
          <label htmlFor="applicationId">Application ID</label>
          <input
            id="applicationId"
            type="text"
            value={applicationId}
            onChange={(e) => setApplicationId(e.target.value)}
          />
        </div>
        <nav className="bca-tabs">
          {allTabs.map((tab) => (
            <button
              key={tab.tabId}
              type="button"
              className={`bca-tab ${activeTab === tab.tabId ? 'active' : ''} ${tab.tabId === SUMMARY_TAB_ID ? 'bca-tab-summary' : ''}`}
              onClick={() => setActiveTab(tab.tabId)}
            >
              {tab.label}
            </button>
          ))}
        </nav>
      </header>

      <main className="bca-content">
        {loadingTabs && <p className="bca-status">Loading tabs...</p>}
        {error && <p className="bca-status bca-error">{error}</p>}

        {!loadingTabs && currentTab && (
          <>
            <h2>{currentTab.label}</h2>
            {isSummaryTab ? (
              <SummaryPanel summary={summary} loading={loadingSummary} error={summaryError} />
            ) : loadingFields ? (
              <p className="bca-status">Fetching {currentTab.label} data...</p>
            ) : (
              <form className="bca-form">
                {Object.entries(fields).map(([key, value]) => (
                  <div className="bca-field" key={key}>
                    <label htmlFor={key}>{formatLabel(key)}</label>
                    <input
                      id={key}
                      type="text"
                      value={value ?? ''}
                      onChange={(e) => handleFieldChange(key, e.target.value)}
                    />
                  </div>
                ))}
              </form>
            )}
          </>
        )}
      </main>
    </div>
  )
}

export default App
