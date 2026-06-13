import { FormEvent, useState } from 'react';
import { api } from '../api/client';

export default function FleetPage() {
  const [iataCode, setIataCode] = useState('LH');
  const [fleet, setFleet] = useState<Record<string, unknown>[]>([]);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSearch(e: FormEvent) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const result = await api.fleet(iataCode.trim().toUpperCase());
      setFleet(result.fleet);
      setMessage(result.message);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load fleet');
      setFleet([]);
      setMessage('');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="page">
      <header className="page-header">
        <h1>Company Fleet</h1>
        <p className="subtitle">Aircraft registered to an air transport company</p>
      </header>

      <form className="inline-form" onSubmit={handleSearch}>
        <label>
          Company IATA code
          <input
            value={iataCode}
            onChange={(e) => setIataCode(e.target.value.toUpperCase())}
            placeholder="e.g. LH, TP"
            maxLength={3}
            required
          />
        </label>
        <button type="submit" className="btn-primary" disabled={loading}>
          {loading ? 'Searching...' : 'Search fleet'}
        </button>
      </form>

      {message && <div className="alert info">{message} ({fleet.length} aircraft)</div>}
      {error && <div className="alert error">{error}</div>}

      {fleet.length > 0 && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Registration</th>
                <th>Status</th>
                <th>Company</th>
              </tr>
            </thead>
            <tbody>
              {fleet.map((aircraft) => (
                <tr key={String(aircraft.registration)}>
                  <td>{String(aircraft.registration)}</td>
                  <td>{String(aircraft.status)}</td>
                  <td>{String(aircraft.company)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
