import SimpleForm from '../../components/SimpleForm';
import { useState } from 'react';
import { api } from '../../api/client';

export function RegisterWeatherPage() {
  return (
    <SimpleForm title="Register Weather Data" fields={[
      { name: 'areaCode', label: 'Area Code' }, { name: 'date', label: 'Date (YYYY-MM-DD)' },
      { name: 'source', label: 'Source', required: false }, { name: 'windSpeedMs', label: 'Wind Speed (m/s)' },
      { name: 'windDirectionDeg', label: 'Wind Direction (deg)' }, { name: 'visibilityKm', label: 'Visibility (km)' },
      { name: 'precipitationType', label: 'Precipitation (NONE/RAIN/SNOW/...)' },
      { name: 'precipitationIntensity', label: 'Precipitation Intensity' }, { name: 'temperatureCelsius', label: 'Temperature (°C)' },
    ]} onSubmit={async (v) => {
      await api.registerWeather({ ...v, windSpeedMs: +v.windSpeedMs, windDirectionDeg: +v.windDirectionDeg,
        visibilityKm: +v.visibilityKm, precipitationIntensity: +v.precipitationIntensity, temperatureCelsius: +v.temperatureCelsius });
    }} />
  );
}

export function ImportBulkWeatherPage() {
  const [isDragging, setIsDragging] = useState(false);
  const [uploadMessage, setUploadMessage] = useState('');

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
      const res = await api.importBulkWeather(file);
      setUploadMessage(res?.message || `Successfully imported ${res?.importedCount || 'multiple'} records.`);
    } catch (err) {
      setUploadMessage(err instanceof Error ? err.message : 'Failed to import file');
    }
  };

  return (
    <div className="page">
      <header className="page-header">
        <h1>Import Bulk Weather Data</h1>
        <p className="subtitle">Upload a CSV file to import meteorological records</p>
      </header>

      <div
        className={`dropzone ${isDragging ? 'dragging' : ''}`}
        onDragOver={onDragOver}
        onDragLeave={onDragLeave}
        onDrop={onDrop}
        style={{
          border: '2px dashed var(--color-primary)',
          borderRadius: '8px',
          padding: '4rem',
          textAlign: 'center',
          marginTop: '2rem',
          backgroundColor: isDragging ? 'rgba(0, 112, 243, 0.1)' : 'transparent',
          transition: 'all 0.2s ease'
        }}
      >
        <p style={{ margin: 0, fontSize: '1.2rem', fontWeight: 'bold' }}>
          {isDragging ? 'Drop file here' : 'Drag & Drop a bulk weather file (.csv) here'}
        </p>
        
        <div style={{ marginTop: '1.5rem' }}>
          <p style={{ fontSize: '0.9rem', color: 'var(--color-text-light)', marginBottom: '0.5rem' }}>Or click to select a file</p>
          <input type="file" accept=".csv" onChange={onFileSelect} />
        </div>

        {uploadMessage && (
          <div style={{ marginTop: '2rem', padding: '1rem', borderRadius: '4px', backgroundColor: uploadMessage.includes('Failed') ? 'rgba(255,0,0,0.1)' : 'rgba(0,255,0,0.1)' }}>
            <p style={{ margin: 0, color: uploadMessage.includes('Failed') ? 'var(--color-danger)' : 'var(--color-success)', fontWeight: 'bold' }}>
              {uploadMessage}
            </p>
          </div>
        )}
      </div>
    </div>
  );
}

export function MonthlyReportPage() {
  const [reportData, setReportData] = useState<{
    plansTotal: number; plansDraft: number; plansApproved: number;
    simulations: number; violations: number;
    month: string; areaCode: string;
    weather: { temp: number; wind: number; rainDays: number; status: string; hasData: boolean };
  } | null>(null);
  const [loading, setLoading] = useState(false);

  return (
    <div className="dashboard-container">
      {!reportData ? (
        <div style={{ maxWidth: '600px', margin: '0 auto' }}>
          <h1 style={{ textAlign: 'center', marginBottom: '2rem', color: 'var(--color-primary)' }}>Monthly Operations Report</h1>
          <SimpleForm title="Generate Report" fields={[
            { name: 'month', label: 'Month (YYYY-MM)' }, { name: 'areaCode', label: 'Area Code (your assigned ACA)' },
          ]} onSubmit={async (v) => {
            setLoading(true);
            let plansTotal = 0;
            let plansDraft = 0;
            let plansApproved = 0;
            let simulations = 0;
            let violations = 0;

            try {
              // 1. Fetch Operations Data using the Monthly Report endpoint (Authorized for Operators)
              // This string contains flight plans and we ignore flights completely as requested.
              const reportRes = await api.monthlyReport(v.month, v.areaCode);
              const text = reportRes.report || '';
              
              const extract = (regex: RegExp) => {
                const match = text.match(regex);
                return match ? parseInt(match[1], 10) : 0;
              };

              plansTotal = extract(/Total Flight Plans:\s*(\d+)/i) || 0;
              plansDraft = extract(/Draft Flight Plans:\s*(\d+)/i) || 0;
              plansApproved = extract(/Approved Flight Plans:\s*(\d+)/i) || 0;
              simulations = extract(/Relatórios locais lidos:\s*(\d+)/i) || 0;
              violations = extract(/Incidentes\/Violações[^:]*:\s*(\d+)/i) || 0;
            } catch (err: any) {
              // Swallow error and print warning to avoid breaking the dashboard display
              console.warn("Failed to gather operations report data:", err);
            }

            // 2. Fetch Weather Data directly from DB
            let monthWeather: any[] = [];
            try {
              const allWeather = await api.weather(v.areaCode);
              monthWeather = allWeather.filter(w => String(w.referenceDate || '').startsWith(v.month));
            } catch (e) {
              // If weather fails (e.g., area code not configured in weather DB), we just proceed with no weather data.
              console.warn("Failed to gather weather data:", e);
            }

            let totalTemp = 0;
            let totalWind = 0;
            let rainDays = 0;
            let validConditions = 0;

            monthWeather.forEach(w => {
              const conditions = (w.conditions as string[]) || [];
              let hasRain = false;
              
              conditions.forEach(condStr => {
                const parts = condStr.split(' | ');
                parts.forEach(part => {
                  if (part.startsWith('Wind: ')) {
                    const m = part.match(/([\d.]+)m\/s/);
                    if (m) { totalWind += parseFloat(m[1]); validConditions++; }
                  }
                  if (part.startsWith('Temp: ')) {
                    const m = part.match(/([\d.-]+)ºC/);
                    if (m) { totalTemp += parseFloat(m[1]); }
                  }
                  if (part.startsWith('Precip: ') && part.includes('RAIN')) {
                    hasRain = true;
                  }
                });
              });
              if (hasRain) rainDays++;
            });

            const hasData = validConditions > 0;
            const avgTemp = hasData ? Math.round((totalTemp / validConditions) * 10) / 10 : 0;
            const avgWind = hasData ? Math.round((totalWind / validConditions) * 10) / 10 : 0;
            const status = hasData && (avgWind > 15 || rainDays > 5) ? 'WARNING' : 'OPTIMAL';

            setReportData({
              plansTotal, plansDraft, plansApproved,
              simulations, violations,
              month: v.month, areaCode: v.areaCode,
              weather: { temp: avgTemp, wind: avgWind, rainDays, status, hasData }
            });
            setLoading(false);
          }} />
          {loading && <p style={{ textAlign: 'center', marginTop: '1rem' }}>Aggregating operational data...</p>}
        </div>
      ) : (
        <div className="report-dashboard animate-fade-in">
          <header className="dash-header">
            <div>
              <h2>Airspace Operations Dashboard</h2>
              <p className="subtitle">Area: <strong>{reportData.areaCode.toUpperCase()}</strong> | Period: <strong>{reportData.month}</strong></p>
            </div>
            <button className="btn btn-secondary" onClick={() => setReportData(null)}>← New Report</button>
          </header>

          <div className="dash-grid">
            {/* Flight Plans Card */}
            <div className="dash-card">
              <div className="card-icon">📋</div>
              <h3>Flight Plans</h3>
              <div className="big-number">{reportData.plansTotal}</div>
              <p className="caption">Total submissions in period</p>
              
              <div className="progress-container">
                <div className="progress-labels">
                  <span>Approved ({reportData.plansApproved})</span>
                  <span>Draft ({reportData.plansDraft})</span>
                </div>
                <div className="progress-bar-bg">
                  <div 
                    className="progress-bar-fill" 
                    style={{ width: `${reportData.plansTotal > 0 ? (reportData.plansApproved / reportData.plansTotal) * 100 : 0}%`, background: 'var(--color-success)' }}
                  />
                </div>
              </div>
            </div>

            {/* Meteorology Card (Real Database Values) */}
            <div className="dash-card weather-card">
              <div className="card-icon">☁️</div>
              <h3>Monthly Meteorology</h3>
              
              <div className="weather-status" style={{ display: 'inline-block', padding: '4px 12px', borderRadius: '20px', fontSize: '0.8rem', fontWeight: 'bold', background: reportData.weather.status === 'OPTIMAL' ? 'rgba(40, 200, 60, 0.2)' : 'rgba(255, 160, 0, 0.2)', color: reportData.weather.status === 'OPTIMAL' ? '#2ecc71' : '#ffb84d', marginBottom: '1rem' }}>
                {reportData.weather.hasData ? `${reportData.weather.status} CONDITIONS` : 'NO DATA'}
              </div>
              
              <div className="weather-stats">
                <div className="w-stat">
                  <span className="w-label">Avg Temp</span>
                  <span className="w-val">{reportData.weather.hasData ? reportData.weather.temp : '--'}°C</span>
                </div>
                <div className="w-stat">
                  <span className="w-label">Avg Wind</span>
                  <span className="w-val">{reportData.weather.hasData ? reportData.weather.wind : '--'} m/s</span>
                </div>
                <div className="w-stat">
                  <span className="w-label">Rain Days</span>
                  <span className="w-val">{reportData.weather.hasData ? reportData.weather.rainDays : '--'}</span>
                </div>
              </div>
            </div>

            {/* Simulations & Violations Card */}
            <div className="dash-card">
              <div className="card-icon">⚠️</div>
              <h3>Simulations & Violations</h3>
              <div className="big-number" style={{ color: reportData.violations > 0 ? '#ffb84d' : 'var(--color-success)' }}>
                {reportData.violations}
              </div>
              <p className="caption">Violations detected in C-Simulator</p>
              
              <div style={{ marginTop: '1.5rem', borderTop: '1px solid rgba(255,255,255,0.1)', paddingTop: '1.5rem', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                <span style={{ fontSize: '0.85rem', color: '#cbd5e0' }}>Local Simulation Reports</span>
                <span style={{ fontSize: '1.2rem', fontWeight: 'bold' }}>{reportData.simulations}</span>
              </div>
            </div>
          </div>

          <style>{`
            .dashboard-container { padding: 2rem; max-width: 1000px; margin: 0 auto; }
            .dash-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 2rem; border-bottom: 1px solid rgba(255,255,255,0.1); padding-bottom: 1rem; }
            .dash-header h2 { margin: 0; font-size: 2rem; background: linear-gradient(90deg, #fff, var(--color-primary)); -webkit-background-clip: text; -webkit-text-fill-color: transparent; }
            .dash-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 1.5rem; }
            .dash-card { background: rgba(30, 35, 45, 0.7); border: 1px solid rgba(255,255,255,0.05); border-radius: 16px; padding: 1.5rem; backdrop-filter: blur(10px); box-shadow: 0 8px 32px rgba(0,0,0,0.2); transition: transform 0.2s; }
            .dash-card:hover { transform: translateY(-5px); border-color: rgba(0, 112, 243, 0.3); }
            .card-icon { font-size: 2rem; margin-bottom: 1rem; }
            .dash-card h3 { margin: 0 0 0.5rem 0; color: #a0aec0; font-size: 1.1rem; text-transform: uppercase; letter-spacing: 1px; }
            .big-number { font-size: 3.5rem; font-weight: 800; line-height: 1; margin-bottom: 0.2rem; }
            .caption { color: var(--color-text-light); font-size: 0.9rem; margin: 0 0 1.5rem 0; }
            
            .progress-container { margin-top: auto; }
            .progress-labels { display: flex; justify-content: space-between; font-size: 0.85rem; margin-bottom: 0.5rem; color: #cbd5e0; }
            .progress-bar-bg { height: 8px; background: rgba(255,255,255,0.1); border-radius: 4px; overflow: hidden; }
            .progress-bar-fill { height: 100%; transition: width 1s cubic-bezier(0.4, 0, 0.2, 1); }
            
            .weather-stats { display: flex; justify-content: space-between; margin-top: 1.5rem; border-top: 1px solid rgba(255,255,255,0.1); padding-top: 1.5rem; }
            .w-stat { display: flex; flex-direction: column; align-items: center; }
            .w-label { font-size: 0.8rem; color: #a0aec0; text-transform: uppercase; margin-bottom: 0.3rem; }
            .w-val { font-size: 1.3rem; font-weight: bold; }
            
            .animate-fade-in { animation: fadeIn 0.6s ease-out forwards; }
            @keyframes fadeIn { from { opacity: 0; transform: translateY(10px); } to { opacity: 1; transform: translateY(0); } }
          `}</style>
        </div>
      )}
    </div>
  );
}

export function SimulationReportPage() {
  const [message, setMessage] = useState('');
  return (
    <>
      <SimpleForm title="Generate Simulation Report (Markdown)" fields={[
        { name: 'textReportPath', label: 'Simulation report .txt path' },
        { name: 'outputMdPath', label: 'Output .md path' },
      ]} onSubmit={async (v) => {
        const r = await api.simulationReport(v.textReportPath, v.outputMdPath) as { message?: string };
        setMessage(r?.message ?? 'Report generated.');
      }} />
      {message && <div className="alert info">{message}</div>}
    </>
  );
}
