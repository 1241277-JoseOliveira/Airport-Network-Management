import { FormEvent, useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { ApiError } from '../api/client';
import { useAuth } from '../auth/AuthContext';

export default function LoginPage() {
  const { user, login } = useAuth();
  const [username, setUsername] = useState('atc1');
  const [password, setPassword] = useState('Password1');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  if (user) {
    return <Navigate to="/" replace />;
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError('');
    setSubmitting(true);
    try {
      await login(username, password);
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Login failed');
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-header">
          <div className="brand-icon large">✈</div>
          <h1>AlSafe</h1>
          <p>Air Traffic Control Management System</p>
        </div>

        <form onSubmit={handleSubmit} className="login-form">
          <label>
            Username
            <input
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              autoComplete="username"
              required
            />
          </label>
          <label>
            Password
            <input
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete="current-password"
              required
            />
          </label>

          {error && <div className="alert error">{error}</div>}

          <button type="submit" className="btn-primary" disabled={submitting}>
            {submitting ? 'Signing in...' : 'Sign in'}
          </button>
        </form>

        <div className="login-hint">
          <p>Demo accounts (password: <code>Password1</code>)</p>
          <ul>
            <li><code>admin</code> — Administrator</li>
            <li><code>atc1</code> — Air Transport Collaborator</li>
            <li><code>pilot1</code> — Pilot</li>
            <li><code>weather1</code> — Weather Person</li>
            <li><code>operator1</code> — Backoffice Operator</li>
            <li><code>fco1</code> — Flight Control Operator</li>
          </ul>
          <p><Link to="/signup-public">Request access (public signup)</Link></p>
        </div>
      </div>
    </div>
  );
}
