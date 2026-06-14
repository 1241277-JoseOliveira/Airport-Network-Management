import { useState, useEffect } from 'react';
import SimpleForm from '../../components/SimpleForm';
import { api } from '../../api/client';

export function AddAircraftPage() {
  return (
    <SimpleForm title="Add Aircraft to Fleet" fields={[
      { name: 'regNumber', label: 'Registration' }, { name: 'modelId', label: 'Model ID' },
      { name: 'companyIata', label: 'Company IATA' }, { name: 'engine', label: 'Engine Model' },
      { name: 'firstClass', label: 'First Class Seats' }, { name: 'businessClass', label: 'Business Seats' },
      { name: 'economyClass', label: 'Economy Seats' }, { name: 'countryCode', label: 'Country Code' },
      { name: 'status', label: 'Status', options: [{ label: 'Active', value: 'ACTIVE' }, { label: 'Maintenance', value: 'MAINTENANCE' }] },
    ]} onSubmit={async (v) => {
      await api.addAircraft({ ...v, modelId: +v.modelId, firstClass: +v.firstClass, businessClass: +v.businessClass, economyClass: +v.economyClass });
    }} />
  );
}

export function RetireAircraftPage() {
  return (
    <SimpleForm title="Retire Aircraft" fields={[{ name: 'registration', label: 'Registration' }]}
      onSubmit={async (v) => { await api.retireAircraft(v.registration); }} />
  );
}

export function AddPilotPage() {
  const [companies, setCompanies] = useState<{ label: string; value: string }[]>([]);
  const [models, setModels] = useState<{ label: string; value: string }[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([api.fleetCompanies(), api.pilotModels()])
      .then(([comps, mods]) => {
        setCompanies(comps.map(c => ({ label: `${c.designation} (${c.iata})`, value: String(c.iata) })));
        setModels(mods.map(m => ({ label: `${m.name} (${m.manufacturer})`, value: String(m.id) })));
      })
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="page fade-in"><div className="alert info">Loading options...</div></div>;

  return (
    <SimpleForm title="Add Pilot" fields={[
      { name: 'username', label: 'Username' }, { name: 'password', label: 'Password', type: 'password' },
      { name: 'firstName', label: 'First Name' }, { name: 'lastName', label: 'Last Name' },
      { name: 'email', label: 'Email' }, { name: 'phoneNumber', label: 'Phone' },
      { name: 'companyIata', label: 'Company IATA', options: companies },
      { name: 'certifiedModelIds', label: 'Certified Models', options: models, multiple: true },
    ]} onSubmit={async (v) => {
      const modelIds = Array.isArray(v.certifiedModelIds) ? v.certifiedModelIds.map((id: string) => +id) : [];
      await api.addPilot({ ...v, certifiedModelIds: modelIds });
    }} />
  );
}

export function DeactivatePilotPage() {
  const [pilots, setPilots] = useState<Record<string, any>[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const loadPilots = () => {
    setLoading(true);
    api.activePilots()
      .then(setPilots)
      .catch(err => setError(err instanceof Error ? err.message : 'Failed to load pilots'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadPilots();
  }, []);

  const handleDeactivate = async (username: string) => {
    setError('');
    setSuccess('');
    try {
      await api.deactivatePilot(username);
      setSuccess(`Pilot ${username} deactivated successfully.`);
      loadPilots();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to deactivate pilot');
    }
  };

  return (
    <div className="page fade-in">
      <header className="page-header">
        <span className="page-eyebrow">Operations</span>
        <h1>Deactivate Pilot</h1>
        <p className="subtitle">Select an active pilot to deactivate</p>
      </header>

      {error && <div className="alert error fade-in" style={{ marginBottom: '1.5rem' }}>{error}</div>}
      {success && <div className="alert info fade-in" style={{ marginBottom: '1.5rem' }}>{success}</div>}

      {loading ? (
        <div className="alert info">Loading pilots...</div>
      ) : (
        <div className="table-wrap glass-panel">
          <table>
            <thead>
              <tr>
                <th>Username</th>
                <th>Company</th>
                <th>Certified Models Count</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {pilots.length === 0 ? (
                <tr>
                  <td colSpan={4} className="empty">No active pilots found.</td>
                </tr>
              ) : (
                pilots.map((p) => (
                  <tr key={String(p.username)}>
                    <td>{String(p.username)}</td>
                    <td>{String(p.company || '')}</td>
                    <td>{String(p.certifiedModelsCount ?? 0)}</td>
                    <td>
                      <button
                        className="btn-secondary"
                        onClick={() => handleDeactivate(String(p.username))}
                      >
                        Deactivate
                      </button>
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

export function CreateRoutePage() {
  return (
    <SimpleForm title="Create Flight Route" fields={[
      { name: 'designator', label: 'Route Designator' }, { name: 'originIata', label: 'Origin IATA' }, { name: 'destIata', label: 'Destination IATA' },
    ]} onSubmit={async (v) => { await api.createRoute(v); }} />
  );
}

export function DeleteRoutesPage() {
  return (
    <SimpleForm title="Delete Specific Flight Route" subtitle="Warning: This bypasses flight validations and deletes the route directly" fields={[
      { name: 'designator', label: 'Route Designator' },
    ]} onSubmit={async (v) => { await api.deleteRoute(v.designator); }} />
  );
}

export function CreateFlightPage() {
  return (
    <SimpleForm title="Create Flight" fields={[
      { name: 'aircraftRegistration', label: 'Aircraft Registration' },
      { name: 'routeDesignator', label: 'Route Designator' },
      { name: 'scheduledDeparture', label: 'Scheduled Departure (ISO-8601)' },
    ]} onSubmit={async (v) => { await api.createFlight(v); }} />
  );
}
