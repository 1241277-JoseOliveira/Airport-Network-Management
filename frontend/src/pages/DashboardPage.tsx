import { Link } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import {
  Users, UserPlus, UserX, UserMinus, ClipboardList,
  PlaneTakeoff, Radio, Plane, Settings2, Link2, Building2, Users2, Edit, Ban,
  LayoutDashboard, Wind, FileBarChart, CloudSun, Upload, CalendarRange, Route,
  PlusCircle, Trash2, BookOpen, FilePlus, FileInput, CheckSquare, CloudRain,
  ChevronRight,
} from 'lucide-react';

// Icon map: path → Lucide component
const ICON_MAP: Record<string, React.ComponentType<{ size?: number }>> = {
  '/admin/users':              Users,
  '/admin/users/add':          UserPlus,
  '/admin/users/inactive':     UserX,
  '/admin/users/deactivate':   UserMinus,
  '/admin/signups':            ClipboardList,
  '/admin/airports':           PlaneTakeoff,
  '/admin/areas':              Radio,
  '/admin/aircraft-models':    Plane,
  '/admin/engine-models':      Settings2,
  '/admin/aircraft-engines':   Link2,
  '/admin/companies':          Building2,
  '/admin/collaborators':      Users2,
  '/admin/collaborators/list': Users2,
  '/admin/collaborators/edit': Edit,
  '/admin/collaborators/disable': Ban,
  '/pilots':                   Users2,
  '/fleet':                    Plane,
  '/atcc/add-aircraft':        PlusCircle,
  '/atcc/retire-aircraft':     Trash2,
  '/atcc/add-pilot':           UserPlus,
  '/atcc/deactivate-pilot':    UserMinus,
  '/atcc/create-route':        Route,
  '/atcc/delete-routes':       Trash2,
  '/atcc/create-flight':       PlaneTakeoff,
  '/pilot/flight-plans':       BookOpen,
  '/pilot/create-plan':        FilePlus,
  '/pilot/import-plan':        FileInput,
  '/pilot/validate-plan':      CheckSquare,
  '/pilot/insert-weather':     CloudSun,
  '/weather':                  CloudSun,
  '/weather/register':         Wind,
  '/weather/import-bulk':      Upload,
  '/reports/monthly':          FileBarChart,
  '/reports/simulation':       CalendarRange,
};

function FeatureCard({ label, path, index }: { label: string; path: string; index: number }) {
  const Icon = ICON_MAP[path] ?? LayoutDashboard;
  return (
    <Link
      to={path}
      className="feature-card"
      style={{ animationDelay: `${index * 0.04}s` }}
    >
      <div className="feature-card-top">
        <div className="feature-card-icon">
          <Icon size={18} />
        </div>
      </div>
      <div className="feature-card-bottom">
        <h2>{label}</h2>
        <span className="feature-arrow">
          <ChevronRight size={14} />
        </span>
      </div>
    </Link>
  );
}

export default function DashboardPage() {
  const { user, hasRole } = useAuth();

  const roleLabel = user?.roles[0]?.replace(/_/g, ' ') ?? 'OPERATOR';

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

  let cardIndex = 0;

  return (
    <div className="page fade-in">
      <header className="page-header">
        <span className="page-eyebrow">Role: {roleLabel}</span>
        <h1>OPERATIONS CENTER</h1>
        <p className="subtitle">Welcome, {user?.username} — all authorized operations below</p>
      </header>

      {sections.filter((s) => hasRole(...s.role)).map((s) => (
        <section key={s.role.join()} className="dash-section">
          <div className="cards-grid">
            {s.links.map(([label, path]) => {
              const i = cardIndex++;
              return <FeatureCard key={path} label={label} path={path} index={i} />;
            })}
          </div>
        </section>
      ))}

      <p className="subtitle" style={{ marginTop: '2rem', fontSize: '0.72rem' }}>
        <Link to="/signup-public" style={{ color: 'var(--text-secondary)', textDecoration: 'underline' }}>
          Public signup (no login required)
        </Link>
      </p>
    </div>
  );
}
