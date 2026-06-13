import { Link } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function DashboardPage() {
  const { user, hasRole } = useAuth();

  const sections = [
    { role: ['ADMIN', 'POWER_USER'], links: [
      ['Users', '/admin/users'], ['Add User', '/admin/users/add'], ['Inactive Users', '/admin/users/inactive'],
      ['Deactivate User', '/admin/users/deactivate'], ['Signup Requests', '/admin/signups'],
    ]},
    { role: ['BACKOFFICE_OPERATOR', 'POWER_USER'], links: [
      ['Airports', '/admin/airports'], ['Air Control Areas', '/admin/areas'],
      ['Aircraft Models', '/admin/aircraft-models'], ['Engine Models', '/admin/engine-models'],
      ['Aircraft ↔ Engine', '/admin/aircraft-engines'], ['Companies', '/admin/companies'],
      ['Collaborators', '/admin/collaborators'], ['Edit Collaborator', '/admin/collaborators/edit'],
      ['Disable Collaborator', '/admin/collaborators/disable'],
    ]},
    { role: ['AIR_TRANSPORT_COMPANY_COLLABORATOR'], links: [
      ['Pilot Roster', '/pilots'], ['Company Fleet', '/fleet'],
      ['Add Aircraft', '/atcc/add-aircraft'], ['Retire Aircraft', '/atcc/retire-aircraft'],
      ['Add Pilot', '/atcc/add-pilot'], ['Deactivate Pilot', '/atcc/deactivate-pilot'],
      ['Create Route', '/atcc/create-route'], ['Delete Routes', '/atcc/delete-routes'],
      ['Create Flight', '/atcc/create-flight'],
    ]},
    { role: ['PILOT'], links: [
      ['Flight Plans', '/pilot/flight-plans'], ['Create Flight Plan', '/pilot/create-plan'],
      ['Import Flight Plan', '/pilot/import-plan'], ['Validate Flight Plan', '/pilot/validate-plan'],
      ['Insert Weather in Plan', '/pilot/insert-weather'], ['Weather Data', '/weather'],
    ]},
    { role: ['WEATHER_PERSON', 'BACKOFFICE_OPERATOR'], links: [
      ['Consult Weather', '/weather'], ['Register Weather', '/weather/register'],
      ['Import Bulk Weather', '/weather/import-bulk'],
    ]},
    { role: ['FLIGHT_CONTROL_OPERATOR', 'BACKOFFICE_OPERATOR'], links: [
      ['Monthly Report', '/reports/monthly'], ['Simulation Report', '/reports/simulation'],
      ['Consult Weather', '/weather'],
    ]},
  ];

  return (
    <div className="page">
      <header className="page-header">
        <h1>Welcome, {user?.username}</h1>
        <p className="subtitle">AlSafe web console — all operations available by role</p>
      </header>
      {sections.filter((s) => hasRole(...s.role)).map((s, sectionIndex) => (
        <section key={s.role.join()} className="dash-section">
          <div className="cards-grid">
            {s.links.map(([label, path], index) => (
              <Link 
                key={path} 
                to={path} 
                className="feature-card"
                style={{ animationDelay: `${(sectionIndex * s.links.length + index) * 0.05}s` }}
              >
                <h2>{label}</h2>
              </Link>
            ))}
          </div>
        </section>
      ))}
      <p className="subtitle" style={{ marginTop: '2rem' }}><Link to="/signup-public">Public signup (no login)</Link></p>
    </div>
  );
}
