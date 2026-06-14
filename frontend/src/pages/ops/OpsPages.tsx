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
  const [report, setReport] = useState('');
  return (
    <>
      <SimpleForm title="Generate Monthly Statistics Report" fields={[
        { name: 'month', label: 'Month (YYYY-MM)' }, { name: 'areaCode', label: 'Area Code (your assigned ACA)' },
      ]} onSubmit={async (v) => {
        const r = await api.monthlyReport(v.month, v.areaCode);
        setReport(r.report);
      }} />
      {report && <pre className="report-box">{report}</pre>}
    </>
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
