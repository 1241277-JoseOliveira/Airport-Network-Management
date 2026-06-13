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
  return (
    <SimpleForm title="Import Bulk Weather Data (CSV)" fields={[{ name: 'filePath', label: 'Absolute CSV file path' }]}
      onSubmit={async (v) => { await api.importBulkWeather(v.filePath); }} />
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
