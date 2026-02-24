import React, { useState, useEffect } from 'react';
import { statsAPI } from '../services/api';
import authService from '../services/authService';
import LoadingSpinner from '../components/LoadingSpinner';
import { handleApiError, formatRole } from '../utils/helpers';

const DashboardPage = () => {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const user = authService.getUser();

  useEffect(() => {
    loadStats();
  }, []);

  const loadStats = async () => {
    try {
      setLoading(true);
      const response = await statsAPI.getDashboard();
      setStats(response.data);
    } catch (err) {
      setError(handleApiError(err));
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="container">
      <div className="page-header">
        <div>
          <h1>Dashboard</h1>
          <p>Welcome back, {user?.full_name || user?.username}!</p>
        </div>
      </div>

      {error && (
        <div className="alert alert-error">{error}</div>
      )}

      <div className="grid">
        <div className="stat-card">
          <h3>Total Patients</h3>
          <div className="value">{stats?.total_patients || 0}</div>
        </div>

        <div className="stat-card">
          <h3>Total Samples</h3>
          <div className="value">{stats?.total_samples || 0}</div>
        </div>

        <div className="stat-card">
          <h3>Pending Tests</h3>
          <div className="value">{stats?.pending_tests || 0}</div>
        </div>

        <div className="stat-card">
          <h3>Completed Tests</h3>
          <div className="value">{stats?.completed_tests || 0}</div>
        </div>
      </div>

      <div className="card">
        <h2>System Information</h2>
        <div style={{ marginTop: '16px' }}>
          <p><strong>Your Role:</strong> {formatRole(user?.role)}</p>
          <p><strong>Email:</strong> {user?.email || 'Not set'}</p>
          <p><strong>Status:</strong> <span className="badge badge-success">Active</span></p>
        </div>
      </div>

      <div className="card">
        <h2>Quick Links</h2>
        <div style={{ display: 'flex', gap: '10px', marginTop: '16px', flexWrap: 'wrap' }}>
          <a href="/patients" className="btn btn-primary">Manage Patients</a>
          <a href="/samples" className="btn btn-primary">Manage Samples</a>
          <a href="/tests" className="btn btn-primary">Manage Tests</a>
          <a href="/reports" className="btn btn-primary">View Reports</a>
          {authService.hasRole('admin') && (
            <a href="/users" className="btn btn-secondary">Manage Users</a>
          )}
        </div>
      </div>
    </div>
  );
};

export default DashboardPage;
