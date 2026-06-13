import { useEffect, useState } from 'react';
import { api } from '../api/client';

export default function PilotRosterPage() {
  const [pilots, setPilots] = useState<Record<string, unknown>[]>([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.pilotRoster()
      .then(setPilots)
      .catch((err) => setError(err instanceof Error ? err.message : 'Failed to load roster'))
      .finally(() => setLoading(false));
  }, []);

  return (
    <div className="page">
      <header className="page-header">
        <h1>Pilot Roster</h1>
        <p className="subtitle">Company pilots and certification status</p>
      </header>

      {loading && <div className="alert info">Loading pilots...</div>}
      {error && <div className="alert error">{error}</div>}

      {!loading && !error && (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Username</th>
                <th>Company</th>
                <th>Certifications</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {pilots.length === 0 ? (
                <tr>
                  <td colSpan={4} className="empty">No pilots found for your company.</td>
                </tr>
              ) : (
                pilots.map((pilot) => (
                  <tr key={String(pilot.username)}>
                    <td>{String(pilot.username)}</td>
                    <td>{String(pilot.company)}</td>
                    <td>{String(pilot.certifiedModelsCount)}</td>
                    <td>
                      <span className={`badge ${pilot.active ? 'active' : 'inactive'}`}>
                        {pilot.active ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
