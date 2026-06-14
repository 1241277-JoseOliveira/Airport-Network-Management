import { FormEvent, useEffect, useState } from 'react';
import { api } from '../../api/client';
import SimpleForm from '../../components/SimpleForm';

export function FlightPlansListPage() {
  const [plans, setPlans] = useState<Record<string, unknown>[]>([]);
  useEffect(() => { api.listFlightPlans('ALL_ELIGIBLE').then(setPlans).catch(() => setPlans([])); }, []);
  return (
    <div className="page">
      <header className="page-header"><h1>Flight Plans</h1></header>
      <div className="table-wrap">
        <table>
          <thead><tr><th>Designator</th><th>From</th><th>To</th><th>Date</th><th>Status</th></tr></thead>
          <tbody>
            {plans.map((p) => (
              <tr key={String(p.designator)}>
                <td>{String(p.designator)}</td><td>{String(p.from)}</td><td>{String(p.to)}</td>
                <td>{String(p.date)}</td><td>{String(p.status)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export function CreateFlightPlanPage() {
  const [form, setForm] = useState({
    flightDesignator: '',
    flightType: 'REGULAR',
    routeDesignator: '',
    globalDepartureAirport: '',
    globalDepartureDate: '',
    globalDepartureTime: '',
    globalArrivalAirport: '',
    globalArrivalDate: '',
    globalArrivalTime: '',
    aircraftRegistration: '',
  });
  const [legs, setLegs] = useState<{ departureAirport: string; departureDate: string; departureTime: string; arrivalAirport: string; arrivalDate: string; arrivalTime: string }[]>([]);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
    setForm({ ...form, [e.target.name]: e.target.value });
  };

  const handleLegChange = (index: number, field: string, value: string) => {
    const newLegs = [...legs];
    newLegs[index] = { ...newLegs[index], [field]: value } as any;
    setLegs(newLegs);
  };

  const addLeg = () => {
    setLegs([...legs, { departureAirport: '', departureDate: '', departureTime: '', arrivalAirport: '', arrivalDate: '', arrivalTime: '' }]);
  };

  const removeLeg = (index: number) => {
    setLegs(legs.filter((_, i) => i !== index));
  };

  async function submit(e: FormEvent) {
    e.preventDefault();
    setError('');
    setSuccess('');
    try {
      const payload = {
        ...form,
        legs: legs,
      };
      await api.createFlightPlan(payload);
      setSuccess('Flight plan created.');
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to create flight plan');
    }
  }

  return (
    <div className="page">
      <header className="page-header"><h1>Create Flight Plan</h1></header>
      <form className="form-card" onSubmit={submit}>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
          <label>Flight Designator<input name="flightDesignator" value={form.flightDesignator} onChange={handleChange} required /></label>
          <label>Flight Type
            <select name="flightType" value={form.flightType} onChange={handleChange}>
              <option value="REGULAR">REGULAR</option>
              <option value="CHARTER">CHARTER</option>
              <option value="CARGO">CARGO</option>
              <option value="MILITARY">MILITARY</option>
            </select>
          </label>
          <label>Route Designator<input name="routeDesignator" value={form.routeDesignator} onChange={handleChange} required /></label>
          <label>Aircraft Registration<input name="aircraftRegistration" value={form.aircraftRegistration} onChange={handleChange} required /></label>
          
          <label>Departure Airport (IATA)<input name="globalDepartureAirport" value={form.globalDepartureAirport} onChange={handleChange} required /></label>
          <label>Arrival Airport (IATA)<input name="globalArrivalAirport" value={form.globalArrivalAirport} onChange={handleChange} required /></label>

          <label>Departure Date<input type="date" name="globalDepartureDate" value={form.globalDepartureDate} onChange={handleChange} required /></label>
          <label>Departure Time<input type="time" name="globalDepartureTime" value={form.globalDepartureTime} onChange={handleChange} required /></label>
          
          <label>Arrival Date<input type="date" name="globalArrivalDate" value={form.globalArrivalDate} onChange={handleChange} required /></label>
          <label>Arrival Time<input type="time" name="globalArrivalTime" value={form.globalArrivalTime} onChange={handleChange} required /></label>
        </div>

        <div style={{ marginTop: '2rem' }}>
          <h3>Flight Legs</h3>
          {legs.map((leg, index) => (
            <div key={index} style={{ border: '1px solid var(--border-color)', padding: '1rem', marginBottom: '1rem', borderRadius: '8px', display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
              <h4 style={{ gridColumn: '1 / -1', margin: '0 0 1rem 0' }}>Leg {index + 1}</h4>
              <label>Dep. Airport (IATA)<input value={leg.departureAirport} onChange={(e) => handleLegChange(index, 'departureAirport', e.target.value)} required /></label>
              <label>Arr. Airport (IATA)<input value={leg.arrivalAirport} onChange={(e) => handleLegChange(index, 'arrivalAirport', e.target.value)} required /></label>
              <label>Dep. Date<input type="date" value={leg.departureDate} onChange={(e) => handleLegChange(index, 'departureDate', e.target.value)} required /></label>
              <label>Dep. Time<input type="time" value={leg.departureTime} onChange={(e) => handleLegChange(index, 'departureTime', e.target.value)} required /></label>
              <label>Arr. Date<input type="date" value={leg.arrivalDate} onChange={(e) => handleLegChange(index, 'arrivalDate', e.target.value)} required /></label>
              <label>Arr. Time<input type="time" value={leg.arrivalTime} onChange={(e) => handleLegChange(index, 'arrivalTime', e.target.value)} required /></label>
              <div style={{ gridColumn: '1 / -1', textAlign: 'right' }}>
                <button type="button" className="btn-secondary" onClick={() => removeLeg(index)}>Remove Leg</button>
              </div>
            </div>
          ))}
          <button type="button" className="btn-secondary" onClick={addLeg}>+ Add Leg</button>
        </div>

        <div style={{ marginTop: '2rem' }}>
          {error && <div className="alert error">{error}</div>}
          {success && <div className="alert info">{success}</div>}
          <button type="submit" className="btn-primary">Create Flight Plan</button>
        </div>
      </form>
    </div>
  );
}

export function ImportFlightPlanPage() {
  const [isDragging, setIsDragging] = useState(false);
  const [uploadMessage, setUploadMessage] = useState('');
  const [aircraftRegistration, setAircraftRegistration] = useState('');

  const onDragOver = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(true);
  };

  const onDragLeave = () => setIsDragging(false);

  const onDrop = async (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(false);
    const file = e.dataTransfer.files[0];
    if (file) handleUpload(file);
  };

  const onFileSelect = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) handleUpload(file);
  };

  const handleUpload = async (file: File) => {
    setUploadMessage('Uploading...');
    try {
      await api.importFlightPlan(file, aircraftRegistration);
      setUploadMessage('Successfully imported flight plan.');
    } catch (err) {
      setUploadMessage(err instanceof Error ? err.message : 'Failed to import file');
    }
  };

  return (
    <div className="page fade-in">
      <header className="page-header">
        <h1>Import Flight Plan (DSL file)</h1>
        <p className="subtitle">Upload a DSL file to import a flight plan</p>
      </header>

      <div style={{ marginBottom: '1.5rem', maxWidth: '400px' }}>
        <label>
          Aircraft Registration (optional)
          <input 
            type="text" 
            value={aircraftRegistration} 
            onChange={(e) => setAircraftRegistration(e.target.value)} 
            placeholder="e.g. CS-TJF" 
            className="search-input"
            style={{ marginTop: '0.5rem', width: '100%', borderRadius: '8px' }}
          />
        </label>
      </div>

      <div
        className={`dropzone ${isDragging ? 'dragging' : ''}`}
        onDragOver={onDragOver}
        onDragLeave={onDragLeave}
        onDrop={onDrop}
        style={{
          border: '2px dashed var(--primary)',
          borderRadius: '16px',
          padding: '4rem',
          textAlign: 'center',
          backgroundColor: isDragging ? 'hsla(var(--primary-hue), 85%, 65%, 0.1)' : 'var(--bg-card)',
          transition: 'all 0.3s ease',
          cursor: 'pointer'
        }}
      >
        <p style={{ margin: 0, fontSize: '1.2rem', fontWeight: 'bold' }}>
          {isDragging ? 'Drop file here' : 'Drag & Drop a flight plan file (.txt / .dsl) here'}
        </p>
        
        <div style={{ marginTop: '1.5rem' }}>
          <p style={{ fontSize: '0.9rem', color: 'var(--text-muted)', marginBottom: '1rem' }}>Or click to select a file</p>
          <input type="file" accept=".txt,.dsl" onChange={onFileSelect} />
        </div>

        {uploadMessage && (
          <div className={`alert ${uploadMessage.includes('Failed') ? 'error' : 'info'} fade-in`} style={{ marginTop: '2rem' }}>
            {uploadMessage}
          </div>
        )}
      </div>
    </div>
  );
}

export function ValidateFlightPlanPage() {
  const [report, setReport] = useState('');
  return (
    <>
      <SimpleForm title="Validate / Simulate Flight Plan" fields={[{ name: 'flightPlanId', label: 'Flight Designator' }]}
        onSubmit={async (v) => {
          const r = await api.validateFlightPlan(v.flightPlanId);
          setReport(r.report);
        }} />
      {report && <pre className="report-box">{report}</pre>}
    </>
  );
}

export function InsertWeatherPlanPage() {
  return (
    <SimpleForm title="Insert Weather Data in Flight Plan" fields={[{ name: 'flightDesignator', label: 'Flight Designator' }]}
      onSubmit={async (v) => { await api.insertWeatherInPlan(v.flightDesignator); }} />
  );
}
