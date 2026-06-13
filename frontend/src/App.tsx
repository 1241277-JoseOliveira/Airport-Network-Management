import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './auth/AuthContext';
import Layout from './components/Layout';
import DashboardPage from './pages/DashboardPage';
import FleetPage from './pages/FleetPage';
import LoginPage from './pages/LoginPage';
import PilotRosterPage from './pages/PilotRosterPage';
import WeatherPage from './pages/WeatherPage';
import { UsersListPage, AddUserPage, SignupRequestsPage, PublicSignupPage, InactiveUsersPage, DeactivateUserPage } from './pages/admin/AdminPages';
import { AirportsPage, AirControlAreasPage, AircraftModelsPage, CompaniesPage, CollaboratorsPage, EditCollaboratorPage, DisableCollaboratorPage, EngineModelsPage, AircraftEngineLinkPage, ListCollaboratorsPage } from './pages/admin/ConfigPages';
import { AddAircraftPage, RetireAircraftPage, AddPilotPage, DeactivatePilotPage, CreateRoutePage, DeleteRoutesPage, CreateFlightPage } from './pages/atcc/AtccPages';
import { FlightPlansListPage, CreateFlightPlanPage, ImportFlightPlanPage, ValidateFlightPlanPage, InsertWeatherPlanPage } from './pages/pilot/PilotPages';
import { RegisterWeatherPage, ImportBulkWeatherPage, MonthlyReportPage, SimulationReportPage } from './pages/ops/OpsPages';

function ProtectedRoute({ children }: { children: React.ReactNode }) {
  const { user, loading } = useAuth();
  if (loading) return <div className="loading-screen">Loading AlSafe...</div>;
  if (!user) return <Navigate to="/login" replace />;
  return <>{children}</>;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/signup-public" element={<PublicSignupPage />} />
      <Route path="/" element={<ProtectedRoute><Layout /></ProtectedRoute>}>
        <Route index element={<DashboardPage />} />
        <Route path="pilots" element={<PilotRosterPage />} />
        <Route path="fleet" element={<FleetPage />} />
        <Route path="weather" element={<WeatherPage />} />
        <Route path="admin/users" element={<UsersListPage />} />
        <Route path="admin/users/add" element={<AddUserPage />} />
        <Route path="admin/users/inactive" element={<InactiveUsersPage />} />
        <Route path="admin/users/deactivate" element={<DeactivateUserPage />} />
        <Route path="admin/signups" element={<SignupRequestsPage />} />
        <Route path="admin/airports" element={<AirportsPage />} />
        <Route path="admin/areas" element={<AirControlAreasPage />} />
        <Route path="admin/aircraft-models" element={<AircraftModelsPage />} />
        <Route path="admin/engine-models" element={<EngineModelsPage />} />
        <Route path="admin/aircraft-engines" element={<AircraftEngineLinkPage />} />
        <Route path="admin/companies" element={<CompaniesPage />} />
        <Route path="admin/collaborators" element={<CollaboratorsPage />} />
        <Route path="admin/collaborators/list" element={<ListCollaboratorsPage />} />
        <Route path="admin/collaborators/edit" element={<EditCollaboratorPage />} />
        <Route path="admin/collaborators/disable" element={<DisableCollaboratorPage />} />
        <Route path="atcc/add-aircraft" element={<AddAircraftPage />} />
        <Route path="atcc/retire-aircraft" element={<RetireAircraftPage />} />
        <Route path="atcc/add-pilot" element={<AddPilotPage />} />
        <Route path="atcc/deactivate-pilot" element={<DeactivatePilotPage />} />
        <Route path="atcc/create-route" element={<CreateRoutePage />} />
        <Route path="atcc/delete-routes" element={<DeleteRoutesPage />} />
        <Route path="atcc/create-flight" element={<CreateFlightPage />} />
        <Route path="pilot/flight-plans" element={<FlightPlansListPage />} />
        <Route path="pilot/create-plan" element={<CreateFlightPlanPage />} />
        <Route path="pilot/import-plan" element={<ImportFlightPlanPage />} />
        <Route path="pilot/validate-plan" element={<ValidateFlightPlanPage />} />
        <Route path="pilot/insert-weather" element={<InsertWeatherPlanPage />} />
        <Route path="weather/register" element={<RegisterWeatherPage />} />
        <Route path="weather/import-bulk" element={<ImportBulkWeatherPage />} />
        <Route path="reports/monthly" element={<MonthlyReportPage />} />
        <Route path="reports/simulation" element={<SimulationReportPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
