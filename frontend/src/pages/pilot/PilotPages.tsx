import { FormEvent, useEffect, useState } from 'react';
import { api } from '../../api/client';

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
  const [activeTab, setActiveTab] = useState<'SINGLE' | 'BATCH'>('BATCH');
  const [blocks, setBlocks] = useState<Record<string, Record<string, unknown>[]>>({});
  const [loading, setLoading] = useState(true);
  const [selectedBlock, setSelectedBlock] = useState<string | null>(null);
  const [selectedFlights, setSelectedFlights] = useState<string[]>([]);
  const [simulating, setSimulating] = useState(false);
  const [report, setReport] = useState<{ passed: boolean; text: string } | null>(null);
  const [error, setError] = useState('');

  // For Single Mode
  const [singleDesignator, setSingleDesignator] = useState('');

  const loadBlocks = async () => {
    setLoading(true);
    try {
      const data = await api.concurrencyBlocks();
      setBlocks(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load concurrency blocks');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadBlocks(); }, []);

  const toggleFlight = (designator: string) => {
    setSelectedFlights(prev => 
      prev.includes(designator) ? prev.filter(f => f !== designator) : [...prev, designator]
    );
  };

  const runBatchSimulation = async () => {
    if (selectedFlights.length === 0) return;
    setSimulating(true);
    setError('');
    setReport(null);
    try {
      const result = await api.validateBatch(selectedFlights);
      setReport({ passed: result.passed, text: result.report });
      if (result.passed) {
        loadBlocks();
        setSelectedBlock(null);
        setSelectedFlights([]);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Batch simulation failed');
    } finally {
      setSimulating(false);
    }
  };

  const runSingleSimulation = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!singleDesignator) return;
    setSimulating(true);
    setError('');
    setReport(null);
    try {
      const result = await api.validateFlightPlan(singleDesignator);
      setReport({ passed: result.passed, text: result.report });
      if (result.passed) {
        loadBlocks();
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Single simulation failed');
    } finally {
      setSimulating(false);
    }
  };

  const blockNames = Object.keys(blocks);

  return (
    <div className="page fade-in">
      <header className="page-header" style={{ marginBottom: '1.5rem' }}>
        <span className="page-eyebrow">Operations</span>
        <h1>Validate / Simulate Flight Plans</h1>
        <p className="subtitle">Run C-Simulator for physics and collision validation.</p>
      </header>

      {/* Tabs */}
      <div style={{ display: 'flex', gap: '1rem', borderBottom: '1px solid var(--border-color)', marginBottom: '2rem' }}>
        <button 
          className="btn-secondary"
          style={{ borderBottom: activeTab === 'BATCH' ? '2px solid var(--primary)' : 'none', borderRadius: '8px 8px 0 0', backgroundColor: activeTab === 'BATCH' ? 'var(--bg-card)' : 'transparent' }}
          onClick={() => { setActiveTab('BATCH'); setReport(null); setError(''); }}
        >
          Concurrency Blocks (Batch)
        </button>
        <button 
          className="btn-secondary"
          style={{ borderBottom: activeTab === 'SINGLE' ? '2px solid var(--primary)' : 'none', borderRadius: '8px 8px 0 0', backgroundColor: activeTab === 'SINGLE' ? 'var(--bg-card)' : 'transparent' }}
          onClick={() => { setActiveTab('SINGLE'); setReport(null); setError(''); }}
        >
          Direct Search (Single)
        </button>
      </div>

      {error && <div className="alert error fade-in" style={{ marginBottom: '1.5rem' }}>{error}</div>}

      {/* SINGLE MODE */}
      {activeTab === 'SINGLE' && (
        <div className="glass-panel fade-in" style={{ padding: '2rem', maxWidth: '600px' }}>
          <form onSubmit={runSingleSimulation}>
            <label style={{ display: 'block', marginBottom: '1.5rem' }}>
              <strong>Flight Designator</strong>
              <input 
                type="text" 
                value={singleDesignator} 
                onChange={e => setSingleDesignator(e.target.value)} 
                required 
                placeholder="e.g. TP123"
                style={{ width: '100%', padding: '0.75rem', marginTop: '0.5rem', borderRadius: '8px', border: '1px solid var(--border-color)', backgroundColor: 'var(--bg-body)', color: 'var(--text-color)' }}
              />
            </label>
            <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
              <button type="submit" className="btn-primary" disabled={simulating || !singleDesignator}>
                {simulating ? 'Simulating...' : 'Run Simulation'}
              </button>
            </div>
          </form>
        </div>
      )}

      {/* BATCH MODE */}
      {activeTab === 'BATCH' && (
        <>
          {loading ? (
            <div className="alert info">Radar scanning for DRAFT flight plans...</div>
          ) : blockNames.length === 0 ? (
            <div className="glass-panel" style={{ padding: '3rem', textAlign: 'center' }}>
              <h2 style={{ margin: 0, color: 'var(--text-muted)' }}>No DRAFT flight plans pending validation.</h2>
            </div>
          ) : (
            <div style={{ display: 'flex', gap: '2rem', flexWrap: 'wrap' }} className="fade-in">
              {/* Blocks List */}
              <div style={{ flex: '1', minWidth: '300px' }}>
                <h3 style={{ marginBottom: '1rem' }}>Traffic Blocks</h3>
                <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                  {blockNames.map(name => {
                    const count = blocks[name].length;
                    const isSelected = selectedBlock === name;
                    return (
                      <div 
                        key={name}
                        className="glass-panel"
                        style={{ 
                          padding: '1.5rem', 
                          cursor: 'pointer',
                          border: isSelected ? '2px solid var(--primary)' : '1px solid var(--border-color)',
                          transform: isSelected ? 'translateY(-2px)' : 'none',
                          transition: 'all 0.2s ease',
                          backgroundColor: isSelected ? 'hsla(var(--primary-hue), 85%, 65%, 0.1)' : 'var(--bg-card)'
                        }}
                        onClick={() => { setSelectedBlock(name); setSelectedFlights([]); }}
                      >
                        <h4 style={{ margin: '0 0 0.5rem 0' }}>{name}</h4>
                        <span className="page-eyebrow" style={{ fontSize: '0.8rem' }}>{count} Overlapping Flights</span>
                      </div>
                    );
                  })}
                </div>
              </div>

              {/* Flights in Selected Block */}
              <div style={{ flex: '2', minWidth: '400px' }}>
                {selectedBlock ? (
                  <div className="glass-panel fade-in" style={{ padding: '2rem' }}>
                    <h3 style={{ marginTop: 0 }}>Concurrent Flights in {selectedBlock.split(' - ')[1] || selectedBlock}</h3>
                    <p style={{ color: 'var(--text-muted)', marginBottom: '1.5rem' }}>Select flights to simulate together.</p>
                    
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                      {blocks[selectedBlock].map((flight: any) => {
                        const desig = String(flight.designator);
                        const isChecked = selectedFlights.includes(desig);
                        return (
                          <label 
                            key={desig} 
                            style={{ 
                              display: 'flex', 
                              alignItems: 'center', 
                              gap: '1rem',
                              padding: '1rem',
                              borderRadius: '8px',
                              backgroundColor: 'var(--bg-body)',
                              border: '1px solid var(--border-color)',
                              cursor: 'pointer',
                              transition: 'background-color 0.2s ease'
                            }}
                          >
                            <input 
                              type="checkbox" 
                              checked={isChecked}
                              onChange={() => toggleFlight(desig)}
                              style={{ width: '1.2rem', height: '1.2rem', accentColor: 'var(--primary)' }}
                            />
                            <div style={{ flex: 1, display: 'flex', justifyContent: 'space-between' }}>
                              <strong>{desig}</strong>
                              <span style={{ color: 'var(--text-muted)' }}>{String(flight.from)} → {String(flight.to)}</span>
                            </div>
                          </label>
                        );
                      })}
                    </div>

                    <div style={{ marginTop: '2rem', display: 'flex', justifyContent: 'flex-end' }}>
                      <button 
                        className="btn-primary" 
                        disabled={selectedFlights.length === 0 || simulating}
                        onClick={runBatchSimulation}
                      >
                        {simulating ? 'Simulating...' : `Simulate ${selectedFlights.length} Flights`}
                      </button>
                    </div>
                  </div>
                ) : (
                  <div className="glass-panel" style={{ padding: '3rem', textAlign: 'center', opacity: 0.5 }}>
                    <p>Select a block to view flights.</p>
                  </div>
                )}
              </div>
            </div>
          )}
        </>
      )}

      {/* Shared Report View */}
      {simulating && (
        <div className="alert info fade-in" style={{ marginTop: '2rem', textAlign: 'center' }}>
          <strong>Simulation in progress...</strong><br/>
          Analyzing physical boundaries, weather impact, and traffic collision avoidance systems.
        </div>
      )}
      
      {report && (
        <div className={`alert ${report.passed ? 'info' : 'error'} fade-in`} style={{ marginTop: '2rem' }}>
          <h4 style={{ marginTop: 0 }}>{report.passed ? 'SUCCESS: VALIDATED' : 'CRITICAL FAILURE: DRAFT'}</h4>
          <pre style={{ 
            margin: 0, 
            whiteSpace: 'pre-wrap', 
            fontSize: '0.85rem', 
            fontFamily: 'var(--font-mono)',
            maxHeight: '400px',
            overflowY: 'auto'
          }}>
            {report.text}
          </pre>
        </div>
      )}
    </div>
  );
}

export function InsertWeatherPlanPage() {
  const [plans, setPlans] = useState<any[]>([]);
  const [loading, setLoading] = useState(false);
  const [actionLoading, setActionLoading] = useState<string | null>(null);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const loadPlans = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await api.listFlightPlans('ALL_ELIGIBLE');
      setPlans(data);
    } catch (err: any) {
      setError(err instanceof Error ? err.message : 'Failed to retrieve eligible flight plans');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadPlans();
  }, []);

  const handleApplyWeather = async (designator: string) => {
    setActionLoading(designator);
    setMessage('');
    setError('');
    try {
      const res = await api.insertWeatherInPlan(designator);
      setMessage(res.message || 'Weather data successfully applied.');
      await loadPlans();
    } catch (err: any) {
      setError(err instanceof Error ? err.message : 'Failed to apply weather data to flight plan');
    } finally {
      setActionLoading(null);
    }
  };

  return (
    <div className="page fade-in">
      <header className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h1>Apply Weather to Flight Plan</h1>
          <p className="subtitle">Automatically inserts corresponding wind conditions into the selected flight plan</p>
        </div>
        <button className="btn btn-secondary" onClick={loadPlans} disabled={loading} style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
          {loading ? 'Refreshing...' : '🔄 Refresh List'}
        </button>
      </header>

      {error && <div className="alert error fade-in">{error}</div>}
      {message && <div className="alert info fade-in" style={{ whiteSpace: 'pre-wrap' }}>{message}</div>}

      {loading && plans.length === 0 ? (
        <div style={{ textAlign: 'center', padding: '3rem' }}>
          <span className="spinner"></span>
          <p style={{ marginTop: '1rem', color: 'var(--color-text-light)' }}>Loading eligible flight plans...</p>
        </div>
      ) : plans.length === 0 ? (
        <div className="glass-panel" style={{ padding: '3rem', textAlign: 'center', borderRadius: '12px' }}>
          <p style={{ fontSize: '1.2rem', color: 'var(--color-text-light)', margin: 0 }}>
            There are no available Flight Plans (DRAFT or VALIDATED).
          </p>
        </div>
      ) : (
        <div className="table-wrap glass-panel" style={{ marginTop: '1.5rem', borderRadius: '12px' }}>
          <table>
            <thead>
              <tr>
                <th>Designator</th>
                <th>From</th>
                <th>To</th>
                <th>Departure Date</th>
                <th>Status</th>
                <th style={{ textAlign: 'right' }}>Actions</th>
              </tr>
            </thead>
            <tbody>
              {plans.map((p) => (
                <tr key={String(p.designator)} className="fade-in">
                  <td style={{ fontWeight: 'bold', color: 'var(--color-primary)' }}>{String(p.designator)}</td>
                  <td>{String(p.from)}</td>
                  <td>{String(p.to)}</td>
                  <td>{String(p.date)}</td>
                  <td>
                    <span 
                      style={{ 
                        display: 'inline-block',
                        padding: '4px 10px',
                        borderRadius: '12px',
                        fontSize: '0.75rem',
                        fontWeight: 'bold',
                        background: String(p.status).includes('DRAFT') ? 'rgba(255, 160, 0, 0.2)' : 'rgba(40, 200, 60, 0.2)',
                        color: String(p.status).includes('DRAFT') ? '#ffb84d' : '#2ecc71'
                      }}
                    >
                      {String(p.status)}
                    </span>
                  </td>
                  <td style={{ textAlign: 'right' }}>
                    <button 
                      className="btn-primary" 
                      style={{ padding: '6px 12px', fontSize: '0.85rem', display: 'inline-flex', alignItems: 'center', gap: '6px' }}
                      onClick={() => handleApplyWeather(String(p.designator))}
                      disabled={actionLoading !== null}
                    >
                      {actionLoading === String(p.designator) ? (
                        <span className="spinner" style={{ width: '12px', height: '12px', borderWidth: '2px' }}></span>
                      ) : (
                        '☀️ Apply Weather'
                      )}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}

