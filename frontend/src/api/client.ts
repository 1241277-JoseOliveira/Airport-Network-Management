const TOKEN_KEY = 'alsafe_token';
const USER_KEY = 'alsafe_user';

export interface LoginResponse { token: string; username: string; roles: string[]; }
export interface UserProfile { username: string; roles: string[]; }

class ApiError extends Error {
  constructor(message: string, readonly status: number) { super(message); this.name = 'ApiError'; }
}

function getToken() { return localStorage.getItem(TOKEN_KEY); }

export function saveSession(data: LoginResponse) {
  localStorage.setItem(TOKEN_KEY, data.token);
  localStorage.setItem(USER_KEY, JSON.stringify({ username: data.username, roles: data.roles }));
}
export function clearSession() { localStorage.removeItem(TOKEN_KEY); localStorage.removeItem(USER_KEY); }
export function loadStoredUser(): UserProfile | null {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) return null;
  try { return JSON.parse(raw) as UserProfile; } catch { return null; }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const isFormData = typeof FormData !== 'undefined' && options.body instanceof FormData;
  const headers: Record<string, string> = { ...(options.headers as Record<string, string> | undefined) };
  if (!isFormData && !headers['Content-Type']) headers['Content-Type'] = 'application/json';
  const token = getToken();
  if (token) headers.Authorization = `Bearer ${token}`;
  const response = await fetch(path, { ...options, headers });
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try { const body = await response.json(); if (body.error) message = body.error; } catch { /* ignore */ }
    throw new ApiError(message, response.status);
  }
  if (response.status === 204) return undefined as T;
  const text = await response.text();
  return text ? JSON.parse(text) as T : undefined as T;
}

export const api = {
  login: (username: string, password: string) => request<LoginResponse>('/api/auth/login', { method: 'POST', body: JSON.stringify({ username, password }) }),
  me: () => request<UserProfile>('/api/auth/me'),
  logout: () => request<void>('/api/auth/logout', { method: 'POST' }),

  // Signup
  publicSignup: (body: Record<string, string>) => request('/api/signup', { method: 'POST', body: JSON.stringify(body) }),
  pendingSignups: () => request<Record<string, string>[]>('/api/signup/pending'),
  acceptSignup: (username: string) => request('/api/signup/accept', { method: 'POST', body: JSON.stringify({ username }) }),
  refuseSignup: (username: string) => request('/api/signup/refuse', { method: 'POST', body: JSON.stringify({ username }) }),

  // Users
  listUsers: () => request<Record<string, unknown>[]>('/api/users'),
  listInactiveUsers: () => request<Record<string, unknown>[]>('/api/users/inactive'),
  addUser: (body: Record<string, unknown>) => request('/api/users', { method: 'POST', body: JSON.stringify(body) }),
  activateUser: (username: string) => request('/api/users/activate', { method: 'POST', body: JSON.stringify({ username }) }),
  deactivateUser: (username: string) => request('/api/users/deactivate', { method: 'POST', body: JSON.stringify({ username }) }),
  assignableRoles: () => request<string[]>('/api/users/roles'),

  // Airports & areas
  listAirports: () => request<Record<string, unknown>[]>('/api/airports'),
  addAirport: (body: Record<string, unknown>) => request('/api/airports', { method: 'POST', body: JSON.stringify(body) }),
  listAreas: () => request<Record<string, unknown>[]>('/api/air-control-areas'),
  registerArea: (body: Record<string, unknown>) => request('/api/air-control-areas', { method: 'POST', body: JSON.stringify(body) }),

  // Aircraft models
  listModels: () => request<Record<string, unknown>[]>('/api/aircraft/models'),
  listEngines: () => request<Record<string, unknown>[]>('/api/aircraft/engines'),
  listManufacturers: () => request<string[]>('/api/aircraft/manufacturers'),
  createModel: (body: Record<string, unknown>) => request('/api/aircraft/models', { method: 'POST', body: JSON.stringify(body) }),
  createEngine: (body: Record<string, unknown>) => request('/api/aircraft/engines', { method: 'POST', body: JSON.stringify(body) }),
  addEngineToModel: (aircraftModelId: string, engineModelId: string) => request('/api/aircraft/models/add-engine', { method: 'POST', body: JSON.stringify({ aircraftModelId, engineModelId }) }),
  removeEngineFromModel: (aircraftModelId: string, engineModel: string) => request('/api/aircraft/models/remove-engine', { method: 'POST', body: JSON.stringify({ aircraftModelId, engineModel }) }),

  // Companies & collaborators
  listCompanies: () => request<Record<string, unknown>[]>('/api/companies'),
  registerCompany: (body: Record<string, string>) => request('/api/companies', { method: 'POST', body: JSON.stringify(body) }),
  listCustomers: () => request<Record<string, unknown>[]>('/api/collaborators/customers'),
  listCollaborators: (customerId: string) => request<Record<string, unknown>[]>(`/api/collaborators?customerId=${encodeURIComponent(customerId)}`),
  listCompanyEmployers: () => request<Record<string, unknown>[]>('/api/collaborators/employers/companies'),
  listAreaEmployers: () => request<Record<string, unknown>[]>('/api/collaborators/employers/areas'),
  addCollaborator: (body: Record<string, string>) => request('/api/collaborators', { method: 'POST', body: JSON.stringify(body) }),
  editCollaborator: (body: Record<string, string>) => request('/api/collaborators/edit', { method: 'POST', body: JSON.stringify(body) }),
  disableCollaborator: (body: Record<string, string>) => request('/api/collaborators/disable', { method: 'POST', body: JSON.stringify(body) }),

  // Fleet
  fleet: (iataCode: string) => request<{ fleet: Record<string, unknown>[]; message: string }>(`/api/fleet?iataCode=${encodeURIComponent(iataCode)}`),
  pilotRoster: () => request<Record<string, unknown>[]>('/api/pilots/roster'),
  addAircraft: (body: Record<string, unknown>) => request('/api/fleet/operations/add-aircraft', { method: 'POST', body: JSON.stringify(body) }),
  retireAircraft: (registration: string) => request('/api/fleet/operations/retire-aircraft', { method: 'POST', body: JSON.stringify({ registration }) }),
  addPilot: (body: Record<string, unknown>) => request('/api/fleet/operations/add-pilot', { method: 'POST', body: JSON.stringify(body) }),
  activePilots: () => request<Record<string, unknown>[]>('/api/fleet/operations/active-pilots'),
  deactivatePilot: (username: string) => request('/api/fleet/operations/deactivate-pilot', { method: 'POST', body: JSON.stringify({ username }) }),
  fleetModels: () => request<Record<string, unknown>[]>('/api/fleet/operations/models'),
  fleetCompanies: () => request<Record<string, unknown>[]>('/api/fleet/operations/companies'),
  pilotModels: () => request<Record<string, unknown>[]>('/api/fleet/operations/pilot-models'),

  // Routes & flights
  createRoute: (body: Record<string, string>) => request('/api/routes', { method: 'POST', body: JSON.stringify(body) }),
  deleteRoute: (designator: string) => request('/api/routes/delete', { method: 'POST', body: JSON.stringify({ designator }) }),
  assignableAircraft: () => request<Record<string, unknown>[]>('/api/flights/aircraft'),
  createFlight: (body: Record<string, string>) => request('/api/flights', { method: 'POST', body: JSON.stringify(body) }),

  // Flight plans
  listFlightPlans: (filter = 'ALL_ELIGIBLE') => request<Record<string, unknown>[]>(`/api/flight-plans?filter=${filter}`),
  createFlightPlan: (body: unknown) => request('/api/flight-plans', { method: 'POST', body: JSON.stringify(body) }),
  importFlightPlan: (file: File, aircraftRegistration = '') => {
    const formData = new FormData();
    formData.append('file', file);
    if (aircraftRegistration) formData.append('aircraftRegistration', aircraftRegistration);
    return request<Record<string, unknown>>('/api/flight-plans/import', { method: 'POST', body: formData });
  },
  validateFlightPlan: (flightPlanId: string) => request<{ passed: boolean; report: string }>('/api/flight-plans/validate', { method: 'POST', body: JSON.stringify({ flightPlanId }) }),
  concurrencyBlocks: () => request<Record<string, Record<string, unknown>[]>>('/api/flight-plans/concurrency-blocks'),
  validateBatch: (flightPlanIds: string[]) => request<{ passed: boolean; report: string }>('/api/flight-plans/validate-batch', { method: 'POST', body: JSON.stringify({ flightPlanIds }) }),
  insertWeatherInPlan: (flightDesignator: string) => request<{ message: string }>('/api/flight-plans/insert-weather', { method: 'POST', body: JSON.stringify({ flightDesignator }) }),

  // Weather
  weatherAreas: () => request<string[]>('/api/weather/areas'),
  weather: (areaCode: string, date?: string) => {
    let url = `/api/weather?areaCode=${encodeURIComponent(areaCode)}`;
    if (date) url += `&date=${encodeURIComponent(date)}`;
    return request<Record<string, unknown>[]>(url);
  },
  registerWeather: (body: Record<string, unknown>) => request('/api/weather/operations/register', { method: 'POST', body: JSON.stringify(body) }),
  importBulkWeather: (file: File) => {
    const formData = new FormData();
    formData.append('file', file);
    return request<{ importedCount: number; message: string }>('/api/weather/operations/import-bulk', { method: 'POST', body: formData });
  },

  // Reports
  monthlyReport: (month: string, areaCode: string) => request<{ report: string }>('/api/reports/monthly', { method: 'POST', body: JSON.stringify({ month, areaCode }) }),
  simulationReport: (textReportPath: string, outputMdPath: string) => request('/api/reports/simulation', { method: 'POST', body: JSON.stringify({ textReportPath, outputMdPath }) }),
};

export { ApiError };
