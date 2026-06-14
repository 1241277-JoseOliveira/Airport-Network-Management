import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { api } from '../../api/client';
import SimpleForm, { DataList } from '../../components/SimpleForm';

export function UsersListPage() {
  const [users, setUsers] = useState<Record<string, unknown>[]>([]);
  useEffect(() => { api.listUsers().then(setUsers).catch(() => setUsers([])); }, []);
  return <DataList title="Backoffice Users" items={users} columns={['username', 'email', 'active']} />;
}

export function AddUserPage() {
  const [roles, setRoles] = useState<string[]>([]);
  useEffect(() => { api.assignableRoles().then(setRoles).catch(() => undefined); }, []);
  return (
    <SimpleForm title="Add User" fields={[
      { name: 'username', label: 'Username' }, { name: 'password', label: 'Password', type: 'password' },
      { name: 'firstName', label: 'First Name' }, { name: 'lastName', label: 'Last Name' }, { name: 'email', label: 'Email' },
      { name: 'roles', label: 'Roles', options: roles.map(r => ({ label: r, value: r })), multiple: true },
    ]} onSubmit={async (v: Record<string, any>) => {
      const selectedRoles = Array.isArray(v.roles) ? v.roles : [];
      await api.addUser({ ...v, roles: selectedRoles });
    }} />
  );
}

export function InactiveUsersPage() {
  const [users, setUsers] = useState<Record<string, unknown>[]>([]);
  const load = () => api.listInactiveUsers().then(setUsers);
  useEffect(() => { load(); }, []);
  return (
    <div className="page">
      <header className="page-header"><h1>Inactive Users</h1></header>
      <div className="table-wrap">
        <table>
          <thead><tr><th>Username</th><th>Email</th><th>Actions</th></tr></thead>
          <tbody>
            {users.length === 0 ? (
              <tr><td colSpan={3} className="empty">No inactive users.</td></tr>
            ) : users.map((u) => (
              <tr key={String(u.username)}>
                <td>{String(u.username)}</td><td>{String(u.email)}</td>
                <td>
                  <button className="btn-secondary" onClick={() => api.activateUser(String(u.username)).then(load)}>Activate</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export function DeactivateUserPage() {
  return (
    <SimpleForm title="Deactivate User" fields={[{ name: 'username', label: 'Username' }]}
      onSubmit={async (v) => { await api.deactivateUser(v.username); }} />
  );
}

export function SignupRequestsPage() {
  const [items, setItems] = useState<Record<string, string>[]>([]);
  const load = () => api.pendingSignups().then(setItems);
  useEffect(() => { load(); }, []);
  return (
    <div className="page">
      <header className="page-header"><h1>Pending Signup Requests</h1></header>
      <div className="table-wrap">
        <table>
          <thead><tr><th>Username</th><th>Email</th><th>Actions</th></tr></thead>
          <tbody>
            {items.map((s) => (
              <tr key={s.username}>
                <td>{s.username}</td><td>{s.email}</td>
                <td>
                  <button className="btn-secondary" onClick={() => api.acceptSignup(s.username).then(load)}>Accept</button>{' '}
                  <button className="btn-secondary" onClick={() => api.refuseSignup(s.username).then(load)}>Refuse</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

export function PublicSignupPage() {
  return (
    <div className="login-page">
      <div className="login-card" style={{ maxWidth: 640 }}>
        <SimpleForm title="Public Signup" subtitle="Request access to AlSafe (no login required)" fields={[
          { name: 'username', label: 'Username' }, { name: 'password', label: 'Password', type: 'password' },
          { name: 'firstName', label: 'First Name' }, { name: 'lastName', label: 'Last Name' },
          { name: 'email', label: 'Email' }, { name: 'mecanographicNumber', label: 'Mecanographic Number' },
        ]} onSubmit={async (v: Record<string, string>) => { await api.publicSignup(v); }} />
        <p className="subtitle" style={{ textAlign: 'center', marginTop: '1rem' }}>
          <Link to="/login">Back to login</Link>
        </p>
      </div>
    </div>
  );
}
