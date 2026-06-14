import { FormEvent, useEffect, useState } from 'react';
import { api } from '../api/client';

// Helper function to parse the string like: "Wind: 10.5m/s @ 180.0º | Visibility: 10.0km | Precip: NONE (0.0mm/h) | Temp: 20.5ºC"
function parseCondition(condString: string) {
  const parts = condString.split(' | ');
  let wind = '--';
  let visibility = '--';
  let precip = '--';
  let temp = '--';

  parts.forEach(part => {
    if (part.startsWith('Wind: ')) wind = part.replace('Wind: ', '');
    else if (part.startsWith('Visibility: ')) visibility = part.replace('Visibility: ', '');
    else if (part.startsWith('Precip: ')) precip = part.replace('Precip: ', '');
    else if (part.startsWith('Temp: ')) temp = part.replace('Temp: ', '');
  });

  return { wind, visibility, precip, temp };
}

export default function WeatherPage() {
  const [areas, setAreas] = useState<string[]>([]);
  const [areaCode, setAreaCode] = useState('');
  const [records, setRecords] = useState<Record<string, unknown>[]>([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    api.weatherAreas()
      .then((codes) => {
        setAreas(codes);
        if (codes.length > 0) setAreaCode(codes[0]);
      })
      .catch((err) => setError(err instanceof Error ? err.message : 'Failed to load areas'));
  }, []);

  async function handleSearch(e: FormEvent) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const data = await api.weather(areaCode);
      setRecords(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load weather data');
      setRecords([]);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="page fade-in">
      <header className="page-header weather-header">
        <div className="header-icon">
          <span className="weather-icon">🌤️</span>
        </div>
        <div>
          <h1>Meteorological Hub</h1>
          <p className="subtitle">Real-time condition reports for your air control areas</p>
        </div>
      </header>

      <form className="weather-filter-card glass-panel" onSubmit={handleSearch}>
        <div className="input-group">
          <label>Select Air Control Area</label>
          <div className="select-wrapper">
            <select value={areaCode} onChange={(e) => setAreaCode(e.target.value)} required>
              {areas.map((code) => (
                <option key={code} value={code}>{code}</option>
              ))}
            </select>
          </div>
        </div>
        <button type="submit" className="btn-primary weather-search-btn" disabled={loading || !areaCode}>
          {loading ? <span className="spinner"></span> : 'Consult Data'}
        </button>
      </form>

      {error && <div className="alert error">{error}</div>}

      {records.length === 0 && !loading && !error && (
        <div className="weather-empty-state glass-panel">
          <div className="empty-icon">📡</div>
          <h3>Awaiting Transmission</h3>
          <p>No weather records found for the selected area. Choose a different area or import new bulk data.</p>
        </div>
      )}

      {records.length > 0 && (
        <div className="weather-reports-grid">
          {records.map((record, index) => (
            <article key={`${String(record.areaCode)}-${String(record.referenceDate)}-${index}`} className="modern-weather-card">
              <div className="mwc-header">
                <div className="mwc-location">
                  <span className="mwc-area-badge">{String(record.areaCode)}</span>
                  <span className="mwc-source">Source: {String(record.source)}</span>
                </div>
                <div className="mwc-date">
                  <span className="date-icon">📅</span>
                  {String(record.referenceDate)}
                </div>
              </div>
              
              <div className="mwc-conditions">
                {(record.conditions as string[]).map((condStr, i) => {
                  const { wind, visibility, precip, temp } = parseCondition(condStr);
                  return (
                    <div key={i} className="condition-row">
                      <div className="metric">
                        <div className="metric-icon blue">🌬️</div>
                        <div className="metric-details">
                          <span className="metric-label">Wind</span>
                          <span className="metric-value">{wind}</span>
                        </div>
                      </div>
                      <div className="metric">
                        <div className="metric-icon purple">👁️</div>
                        <div className="metric-details">
                          <span className="metric-label">Visibility</span>
                          <span className="metric-value">{visibility}</span>
                        </div>
                      </div>
                      <div className="metric">
                        <div className="metric-icon cyan">🌧️</div>
                        <div className="metric-details">
                          <span className="metric-label">Precipitation</span>
                          <span className="metric-value">{precip}</span>
                        </div>
                      </div>
                      <div className="metric">
                        <div className="metric-icon orange">🌡️</div>
                        <div className="metric-details">
                          <span className="metric-label">Temp</span>
                          <span className="metric-value">{temp}</span>
                        </div>
                      </div>
                    </div>
                  );
                })}
              </div>
            </article>
          ))}
        </div>
      )}
    </div>
  );
}
