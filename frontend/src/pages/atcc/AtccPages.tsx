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
  return (
    <SimpleForm title="Add Pilot" fields={[
      { name: 'username', label: 'Username' }, { name: 'password', label: 'Password', type: 'password' },
      { name: 'firstName', label: 'First Name' }, { name: 'lastName', label: 'Last Name' },
      { name: 'email', label: 'Email' }, { name: 'phoneNumber', label: 'Phone' },
      { name: 'companyIata', label: 'Company IATA' }, { name: 'certifiedModelIds', label: 'Model IDs (comma-separated)' },
    ]} onSubmit={async (v) => {
      await api.addPilot({ ...v, certifiedModelIds: v.certifiedModelIds.split(',').map((id) => +id.trim()) });
    }} />
  );
}

export function DeactivatePilotPage() {
  return (
    <SimpleForm title="Deactivate Pilot" fields={[{ name: 'username', label: 'Pilot Username' }]}
      onSubmit={async (v) => { await api.deactivatePilot(v.username); }} />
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
    <SimpleForm title="Delete Flight Routes" subtitle="Deletes routes scheduled before the given datetime" fields={[
      { name: 'beforeDateTime', label: 'Before DateTime (ISO-8601)' },
    ]} onSubmit={async (v) => { await api.deleteRoutes(v.beforeDateTime); }} />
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
