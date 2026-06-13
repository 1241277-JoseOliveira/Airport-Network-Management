import { FormEvent, useEffect, useState } from 'react';
import { api } from '../api/client';

export default function WeatherPage() {
  const [areas, setAreas] = useState<string[]>([]);
  const [areaCode, setAreaCode] = useState('');
  const [date, setDate] = useState('2025-01-15');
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
      const data = await api.weather(areaCode, date);
      setRecords(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load weather data');
      setRecords([]);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="page">
      <header className="page-header">
        <h1>Weather Data</h1>
        <p className="subtitle">Consult meteorological conditions by area and date</p>
      </header>

      <form className="inline-form" onSubmit={handleSearch}>
        <label>
          Air Control Area
          <select value={areaCode} onChange={(e) => setAreaCode(e.target.value)} required>
            {areas.map((code) => (
              <option key={code} value={code}>{code}</option>
            ))}
          </select>
        </label>
        <label>
          Reference date
          <input type="date" value={date} onChange={(e) => setDate(e.target.value)} required />
        </label>
        <button type="submit" className="btn-primary" disabled={loading || !areaCode}>
          {loading ? 'Loading...' : 'Consult'}
        </button>
      </form>

      {error && <div className="alert error">{error}</div>}

      {records.length === 0 && !loading && !error && (
        <div className="alert info">No weather records found for the selected criteria.</div>
      )}

      <div className="weather-grid">
        {records.map((record, index) => (
          <article key={`${String(record.areaCode)}-${String(record.referenceDate)}-${index}`} className="weather-card">
            <header>
              <strong>{String(record.areaCode)}</strong>
              <span>{String(record.referenceDate)}</span>
            </header>
            <p className="weather-source">Source: {String(record.source)}</p>
            <ul>
              {(record.conditions as string[]).map((condition: string, i: number) => (
                <li key={i}>{condition}</li>
              ))}
            </ul>
          </article>
        ))}
      </div>
    </div>
  );
}
