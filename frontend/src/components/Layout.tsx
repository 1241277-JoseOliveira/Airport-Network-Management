import { NavLink, Outlet } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import RadarLogo from './RadarLogo';

export default function Layout() {
  const { user, logout, hasRole } = useAuth();

  return (
    <div className="app-shell">
      <aside className="sidebar">
        {/* Brand / Logo — radar sweep is via sidebar::before CSS */}
        <div className="brand" style={{ display: 'flex', flexDirection: 'row', alignItems: 'center', gap: '14px' }}>
          <RadarLogo />
          <div>
            <strong>AlSafe</strong>
            <span>Air Traffic Control</span>
          </div>
        </div>

        <nav className="nav">
          <NavLink to="/" end>Dashboard</NavLink>
          {hasRole('AIR_TRANSPORT_COMPANY_COLLABORATOR') && (
            <>
              <NavLink to="/pilots">Pilot Roster</NavLink>
              <NavLink to="/fleet">Company Fleet</NavLink>
              <NavLink to="/atcc/create-flight">Flights</NavLink>
              <NavLink to="/atcc/create-route">Routes</NavLink>
            </>
          )}
          {hasRole('PILOT', 'WEATHER_PERSON', 'FLIGHT_CONTROL_OPERATOR') && (
            <NavLink to="/weather">Weather Data</NavLink>
          )}
          {hasRole('ADMIN', 'POWER_USER') && (
            <>
              <NavLink to="/admin/users">Users</NavLink>
              <NavLink to="/admin/signups">Signups</NavLink>
            </>
          )}
          {hasRole('BACKOFFICE_OPERATOR', 'POWER_USER') && (
            <>
              <NavLink to="/admin/airports">Airports</NavLink>
              <NavLink to="/admin/companies">Companies</NavLink>
            </>
          )}
          {hasRole('FLIGHT_CONTROL_OPERATOR', 'BACKOFFICE_OPERATOR', 'POWER_USER') && (
            <NavLink to="/reports/simulation">Simulation Report</NavLink>
          )}
          {hasRole('PILOT') && (
            <NavLink to="/pilot/flight-plans">Flight Plans</NavLink>
          )}
          {hasRole('WEATHER_PERSON', 'POWER_USER') && (
            <NavLink to="/weather/register">Register Weather</NavLink>
          )}
        </nav>

        <div className="sidebar-footer">
          <div className="user-chip">
            <span className="user-name">{user?.username}</span>
            <span
              className="user-roles"
              data-role={user?.roles.join(' ')}
            >
              {user?.roles.join(' · ')}
            </span>
          </div>
          <button type="button" className="btn-secondary" onClick={logout}>
            Logout
          </button>
        </div>
      </aside>

      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
}
