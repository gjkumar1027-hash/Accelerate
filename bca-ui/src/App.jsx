import { useEffect, useState } from 'react'
import './App.css'

const WRAPPER_BASE_URL = 'http://localhost:9090'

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
    if (!activeTab) return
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

  const handleFieldChange = (key, value) => {
    setFields((prev) => ({ ...prev, [key]: value }))
  }

  const currentTab = tabs.find((tab) => tab.tabId === activeTab)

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
          {tabs.map((tab) => (
            <button
              key={tab.tabId}
              type="button"
              className={`bca-tab ${activeTab === tab.tabId ? 'active' : ''}`}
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
            {loadingFields ? (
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
