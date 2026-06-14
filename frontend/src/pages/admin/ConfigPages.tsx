import { useEffect, useState } from 'react';
import { api } from '../../api/client';
import SimpleForm, { DataList } from '../../components/SimpleForm';

export function AirportsPage() {
  const [airports, setAirports] = useState<Record<string, unknown>[]>([]);
  useEffect(() => { api.listAirports().then(setAirports).catch(() => setAirports([])); }, []);
  return (
    <>
      <DataList title="Airports" items={airports} columns={['iata', 'icao', 'location', 'areaCode']} />
      <SimpleForm title="Register Airport" fields={[
        { name: 'iata', label: 'IATA' }, { name: 'icao', label: 'ICAO' },
        { name: 'locationName', label: 'Location Name' }, { name: 'town', label: 'Town' },
        { name: 'country', label: 'Country' }, { name: 'areaCode', label: 'Area Code' },
        { name: 'lat', label: 'Latitude' }, { name: 'lon', label: 'Longitude' }, { name: 'elevation', label: 'Elevation (m)' },
      ]} onSubmit={async (v) => { await api.addAirport({ ...v, lat: +v.lat, lon: +v.lon, elevation: +v.elevation }); }} />
    </>
  );
}

export function AirControlAreasPage() {
  const [areas, setAreas] = useState<Record<string, unknown>[]>([]);
  useEffect(() => { api.listAreas().then(setAreas).catch(() => setAreas([])); }, []);
  return (
    <>
      <DataList title="Air Control Areas" items={areas} columns={['code', 'fuelCapacity']} />
      <SimpleForm title="Register Air Control Area" subtitle="Enter 4 vertices as lat,lon pairs separated by semicolons (e.g. 41.0,-8.0;41.0,-7.0;40.0,-7.0;40.0,-8.0)" fields={[
        { name: 'code', label: 'Area Code' }, { name: 'fuelLitres', label: 'Fuel Reserve (litres)' },
        { name: 'vertices', label: 'Vertices (lat,lon;...)' },
      ]} onSubmit={async (v) => {
        const vertices = v.vertices.split(';').map((pair) => {
          const [lat, lon] = pair.split(',').map(Number);
          return { lat, lon };
        });
        await api.registerArea({ code: v.code, fuelLitres: +v.fuelLitres, vertices });
      }} />
    </>
  );
}

export function AircraftModelsPage() {
  const [manufacturers, setManufacturers] = useState<{ label: string; value: string }[]>([]);
  const [engines, setEngines] = useState<{ label: string; value: string }[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.listManufacturers()
      .then(manfs => setManufacturers(manfs.map(m => ({ label: m, value: m }))))
      .catch(console.error);

    api.listEngines()
      .then(engs => setEngines(engs.map((e: any) => ({ label: `${e.name} (${e.manufacturer})`, value: e.name }))))
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="page fade-in"><div className="alert info">Loading options...</div></div>;

  return (
    <SimpleForm title="Register Aircraft Model" fields={[
      { name: 'modelName', label: 'Model Name' }, 
      { name: 'manufacturer', label: 'Manufacturer', options: manufacturers.length > 0 ? manufacturers : [{ label: 'Boeing', value: 'Boeing' }, { label: 'Airbus', value: 'Airbus' }] },
      { name: 'type', label: 'Type', options: [
        { label: 'PASSENGER', value: 'PASSENGER' },
        { label: 'CARGO', value: 'CARGO' },
        { label: 'MIXED', value: 'MIXED' }
      ] }, 
      { name: 'motorization', label: 'Motorization', options: [
        { label: 'TURBOPROP', value: 'TURBOPROP' },
        { label: 'TURBOFAN', value: 'TURBOFAN' },
        { label: 'TURBOJET', value: 'TURBOJET' },
        { label: 'RAM_JET', value: 'RAM_JET' },
        { label: 'ELECTRIC_PROPELLER', value: 'ELECTRIC_PROPELLER' },
        { label: 'PISTON', value: 'PISTON' }
      ] },
      { name: 'emptyWeight', label: 'Empty Weight (kg)' }, { name: 'mtow', label: 'MTOW (kg)' },
      { name: 'maxFuel', label: 'Max Fuel (L)' }, { name: 'ceiling', label: 'Service Ceiling (m)' },
      { name: 'speed', label: 'Cruise Speed (km/h)' }, { name: 'wingArea', label: 'Wing Area (m2)' },
      { name: 'cd', label: 'Drag Coefficient' }, { name: 'cl', label: 'Lift Coefficient' },
      { name: 'maxPassengerCapacity', label: 'Max Passengers' }, 
      { name: 'engines', label: 'Engine Models', options: engines.length > 0 ? engines : [{ label: 'Nenhum motor registado. Registe um primeiro!', value: '' }], multiple: true },
    ]} onSubmit={async (v: Record<string, any>) => {
      const selectedEngines = Array.isArray(v.engines) ? v.engines : [];
      await api.createModel({ ...v, engines: selectedEngines,
        emptyWeight: +v.emptyWeight, mtow: +v.mtow, maxFuel: +v.maxFuel, ceiling: +v.ceiling,
        speed: +v.speed, wingArea: +v.wingArea, cd: +v.cd, cl: +v.cl, maxPassengerCapacity: +v.maxPassengerCapacity });
    }} />
  );
}

export function CompaniesPage() {
  return (
    <SimpleForm title="Register Air Transport Company" fields={[
      { name: 'designation', label: 'Designation' }, { name: 'iata', label: 'IATA (2 letters)' }, { name: 'icao', label: 'ICAO' },
    ]} onSubmit={async (v) => { await api.registerCompany(v); }} />
  );
}

export function CollaboratorsPage() {
  const [companies, setCompanies] = useState<any[]>([]);
  const [areas, setAreas] = useState<any[]>([]);

  useEffect(() => {
    Promise.all([api.listCompanyEmployers(), api.listAreaEmployers()])
      .then(([comps, ar]) => {
        setCompanies(comps);
        setAreas(ar);
      }).catch(console.error);
  }, []);

  const employerOptions = [
    ...companies.map(c => ({ label: `${c.id} (Company)`, value: c.id })),
    ...areas.map(a => ({ label: `${a.id} (Area)`, value: a.id }))
  ];

  return (
    <SimpleForm title="Register Collaborator" fields={[
      { name: 'username', label: 'Username' }, { name: 'password', label: 'Password', type: 'password' },
      { name: 'firstName', label: 'First Name' }, { name: 'lastName', label: 'Last Name' },
      { name: 'email', label: 'Email' }, { name: 'phoneNumber', label: 'Phone' },
      { name: 'customerType', label: 'Customer Type', options: [
        { label: 'AIR_TRANSPORT_COMPANY', value: 'AIR_TRANSPORT_COMPANY' },
        { label: 'AIR_CONTROL_AREA', value: 'AIR_CONTROL_AREA' }
      ] },
      { name: 'employerId', label: 'Employer ID', options: employerOptions.length > 0 ? employerOptions : [{ label: 'Loading...', value: '' }] },
      { name: 'positionTitle', label: 'Position Title', options: [
        { label: 'Pilot', value: 'Pilot' },
        { label: 'Senior Pilot', value: 'Senior Pilot' },
        { label: 'Flight Control Operator', value: 'Flight Control Operator' },
        { label: 'Weather Specialist', value: 'Weather Specialist' },
        { label: 'Manager', value: 'Manager' },
        { label: 'Other', value: 'Other' }
      ] },
      { name: 'clearanceDate', label: 'Clearance Date (YYYY-MM-DD)' },
    ]} onSubmit={async (v) => { await api.addCollaborator(v); }} />
  );
}

export function EditCollaboratorPage() {
  return (
    <SimpleForm title="Edit Collaborator Contact" fields={[
      { name: 'customerId', label: 'Customer ID (IATA or Area code)' },
      { name: 'username', label: 'Username' },
      { name: 'email', label: 'New Email' },
      { name: 'phoneNumber', label: 'New Phone' },
    ]} onSubmit={async (v) => { await api.editCollaborator(v); }} />
  );
}

export function DisableCollaboratorPage() {
  return (
    <SimpleForm title="Disable Collaborator" fields={[
      { name: 'customerId', label: 'Customer ID (IATA or Area code)' },
      { name: 'username', label: 'Username' },
    ]} onSubmit={async (v) => { await api.disableCollaborator(v); }} />
  );
}

export function EngineModelsPage() {
  return (
    <SimpleForm title="Register Engine Model" fields={[
      { name: 'modelName', label: 'Model Name' }, { name: 'manufacturer', label: 'Manufacturer' },
      { name: 'type', label: 'Type (TURBOFAN/TURBOPROP/...)' }, { name: 'power', label: 'Power' },
      { name: 'fuelType', label: 'Fuel Type (JET_A/GASOLINE/...)' }, { name: 'efficiency', label: 'Efficiency' },
    ]} onSubmit={async (v) => {
      await api.createEngine({ ...v, power: +v.power, efficiency: +v.efficiency });
    }} />
  );
}

export function AircraftEngineLinkPage() {
  return (
    <>
      <SimpleForm title="Add Engine to Aircraft Model" fields={[
        { name: 'aircraftModelId', label: 'Aircraft Model ID' },
        { name: 'engineModelId', label: 'Engine Model ID' },
      ]} onSubmit={async (v) => { await api.addEngineToModel(v.aircraftModelId, v.engineModelId); }} />
      <SimpleForm title="Remove Engine from Aircraft Model" fields={[
        { name: 'aircraftModelId', label: 'Aircraft Model ID' },
        { name: 'engineModel', label: 'Engine Model Name' },
      ]} onSubmit={async (v) => { await api.removeEngineFromModel(v.aircraftModelId, v.engineModel); }} />
    </>
  );
}

export function ListCollaboratorsPage() {
  const [customerId, setCustomerId] = useState('');
  const [collaborators, setCollaborators] = useState<Record<string, unknown>[]>([]);
  const [error, setError] = useState('');

  const load = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    try {
      const data = await api.listCollaborators(customerId);
      setCollaborators(data);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load collaborators');
      setCollaborators([]);
    }
  };

  return (
    <div className="page">
      <header className="page-header">
        <h1>List Collaborators</h1>
      </header>
      <form className="inline-form" onSubmit={load}>
        <label>
          Customer ID (IATA or Area code)
          <input type="text" value={customerId} onChange={(e) => setCustomerId(e.target.value)} required />
        </label>
        <button type="submit" className="btn-primary" disabled={!customerId}>Load</button>
      </form>
      {error && <div className="alert error">{error}</div>}
      {collaborators.length > 0 && (
        <DataList title="Collaborators" items={collaborators} columns={['username', 'firstName', 'lastName', 'email', 'positionTitle']} />
      )}
    </div>
  );
}
