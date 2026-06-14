import { FormEvent, useEffect, useState } from 'react';
import { api } from '../api/client';
import { Wind, Eye, CloudRain, Thermometer, CloudSun } from 'lucide-react';

// Helper function to parse the string like: "Wind: 10.5m/s @ 180.0º | Visibility: 10.0km | Precip: NONE (0.0mm/h) | Temp: 20.5ºC"
function parseCondition(condString: string) {
  const parts = condString.split(' | ');
  let windSpeed = '--';
  let windDir = '0';
  let windRaw = '--';
  let visibility = '--';
  let precipText = 'NONE';
  let precipRaw = '--';
  let tempRaw = '--';
  let tempVal = 0;
  let visVal = 10;

  parts.forEach(part => {
    if (part.startsWith('Wind: ')) {
      windRaw = part.replace('Wind: ', '');
      const m = windRaw.match(/@\s*([\d.]+)º/);
      if (m) windDir = m[1];
    }
    else if (part.startsWith('Visibility: ')) {
      visibility = part.replace('Visibility: ', '');
      const m = visibility.match(/([\d.]+)/);
      if (m) visVal = parseFloat(m[1]);
    }
    else if (part.startsWith('Precip: ')) {
      precipRaw = part.replace('Precip: ', '');
      if (precipRaw.startsWith('RAIN')) precipText = 'RAIN';
    }
    else if (part.startsWith('Temp: ')) {
      tempRaw = part.replace('Temp: ', '');
      const m = tempRaw.match(/([\d.-]+)/);
      if (m) tempVal = parseFloat(m[1]);
    }
  });

  return { windRaw, windDir, visibility, visVal, precipRaw, precipText, tempRaw, tempVal };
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
        <div>
          <span className="page-eyebrow">ENVIRONMENTAL DATA</span>
          <h1>METEOROLOGICAL HUB</h1>
          <p className="subtitle">Real-time condition reports for your air control areas</p>
        </div>
      </header>

      <form className="weather-filter-card" onSubmit={handleSearch}>
        <div className="input-group">
          <label>SELECT AIR CONTROL AREA</label>
          <div className="select-wrapper">
            <select value={areaCode} onChange={(e) => setAreaCode(e.target.value)} required>
              {areas.map((code) => (
                <option key={code} value={code}>{code}</option>
              ))}
            </select>
          </div>
        </div>
        <button type="submit" className="btn-primary weather-search-btn" disabled={loading || !areaCode}>
          {loading ? <span className="spinner"></span> : 'CONSULT DATA'}
        </button>
      </form>

      {error && <div className="alert error">{error}</div>}

      {records.length === 0 && !loading && !error && (
        <div className="weather-empty-state">
          <CloudSun size={48} className="empty-icon" />
          <h3>AWAITING TRANSMISSION</h3>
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
                  <span className="mwc-source">SOURCE: {String(record.source)}</span>
                </div>
                <div className="mwc-date">
                  {String(record.referenceDate)}
                </div>
              </div>
              
              <div className="mwc-conditions">
                {(record.conditions as string[]).map((condStr, i) => {
                  const { windRaw, windDir, visibility, visVal, precipRaw, precipText, tempRaw, tempVal } = parseCondition(condStr);
                  
                  const visAlert = visVal < 5;
                  const precipAlert = precipText === 'RAIN';
                  const tempClass = tempVal < 5 ? 'temp-cold' : tempVal > 30 ? 'temp-warm' : 'temp-normal';

                  return (
                    <div key={i} className="condition-row">
                      <div className="metric">
                        <span className="metric-label"><Wind size={12}/> WIND</span>
                        <div className="compass-wrapper">
                          <svg className="compass-rose" style={{ transform: `rotate(${windDir}deg)` }} viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                            <path d="M12 2v20M12 2l4 4M12 2L8 6" />
                          </svg>
                          <span className="metric-value">{windRaw}</span>
                        </div>
                      </div>
                      <div className="metric">
                        <span className="metric-label"><Eye size={12}/> VISIBILITY</span>
                        <span className={`metric-value ${visAlert ? 'vis-alert' : ''}`}>{visibility}</span>
                      </div>
                      <div className="metric">
                        <span className="metric-label"><CloudRain size={12}/> PRECIPITATION</span>
                        <span className={`metric-value ${precipAlert ? 'precip-rain' : 'precip-none'}`}>{precipRaw}</span>
                      </div>
                      <div className="metric">
                        <span className="metric-label"><Thermometer size={12}/> TEMPERATURE</span>
                        <span className={`metric-value ${tempClass}`}>{tempRaw}</span>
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
