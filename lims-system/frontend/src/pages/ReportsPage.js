import React, { useState, useEffect } from 'react';
import { reportAPI, patientAPI, testAPI } from '../services/api';
import authService from '../services/authService';
import LoadingSpinner from '../components/LoadingSpinner';
import { handleApiError, formatDate, getStatusBadgeClass } from '../utils/helpers';

const ReportsPage = () => {
  const [reports, setReports] = useState([]);
  const [patients, setPatients] = useState([]);
  const [tests, setTests] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [viewingReport, setViewingReport] = useState(null);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [formData, setFormData] = useState({
    patient_id: '',
    test_id: '',
    content: '',
    status: 'pending',
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setLoading(true);
      const [reportsRes, patientsRes, testsRes] = await Promise.all([
        reportAPI.getAll(),
        patientAPI.getAll(),
        testAPI.getAll(),
      ]);
      setReports(reportsRes.data);
      setPatients(patientsRes.data);
      setTests(testsRes.data);
      setError('');
    } catch (err) {
      setError(handleApiError(err));
    } finally {
      setLoading(false);
    }
  };

  const handleViewReport = (report) => {
    setViewingReport(report);
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setViewingReport(null);
  };

  const handleOpenCreateModal = () => {
    setFormData({
      patient_id: '',
      test_id: '',
      content: '',
      status: 'pending',
    });
    setShowCreateModal(true);
  };

  const handleCloseCreateModal = () => {
    setShowCreateModal(false);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      await reportAPI.create(formData);
      await loadData();
      handleCloseCreateModal();
    } catch (err) {
      setError(handleApiError(err));
    }
  };

  const handleApprove = async (id) => {
    if (!window.confirm('Are you sure you want to approve this report?')) {
      return;
    }

    try {
      await reportAPI.approve(id);
      await loadData();
    } catch (err) {
      setError(handleApiError(err));
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this report?')) {
      return;
    }

    try {
      await reportAPI.delete(id);
      await loadData();
    } catch (err) {
      setError(handleApiError(err));
    }
  };

  const getPatientName = (patientId) => {
    const patient = patients.find((p) => p.id === patientId);
    return patient ? `${patient.first_name} ${patient.last_name}` : 'Unknown';
  };

  const getTestName = (testId) => {
    const test = tests.find((t) => t.id === testId);
    return test ? test.test_name : 'Unknown';
  };

  if (loading) return <LoadingSpinner />;

  const canApprove = authService.hasRole('lab_tech');

  return (
    <div className="container">
      <div className="page-header">
        <h1>Reports</h1>
        <button className="btn btn-primary" onClick={handleOpenCreateModal}>
          Create Report
        </button>
      </div>

      {error && (
        <div className="alert alert-error">{error}</div>
      )}

      <div className="card">
        <div className="table-container">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Patient</th>
                <th>Test</th>
                <th>Generated Date</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {reports.length === 0 ? (
                <tr>
                  <td colSpan="6" style={{ textAlign: 'center', padding: '40px' }}>
                    No reports found. Click "Create Report" to generate one.
                  </td>
                </tr>
              ) : (
                reports.map((report) => (
                  <tr key={report.id}>
                    <td>{report.id}</td>
                    <td>{getPatientName(report.patient_id)}</td>
                    <td>{getTestName(report.test_id)}</td>
                    <td>{formatDate(report.generated_date)}</td>
                    <td>
                      <span className={`badge ${getStatusBadgeClass(report.status)}`}>
                        {report.status}
                      </span>
                    </td>
                    <td>
                      <button
                        className="btn btn-primary btn-small"
                        onClick={() => handleViewReport(report)}
                      >
                        View
                      </button>
                      {canApprove && report.status === 'pending' && (
                        <button
                          className="btn btn-success btn-small"
                          onClick={() => handleApprove(report.id)}
                        >
                          Approve
                        </button>
                      )}
                      <button
                        className="btn btn-danger btn-small"
                        onClick={() => handleDelete(report.id)}
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>

      {showModal && viewingReport && (
        <div className="modal-overlay" onClick={handleCloseModal}>
          <div className="modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: '800px' }}>
            <div className="modal-header">
              <h2>Report Details</h2>
              <button className="modal-close" onClick={handleCloseModal}>
                &times;
              </button>
            </div>

            <div>
              <div style={{ marginBottom: '20px' }}>
                <p><strong>Report ID:</strong> {viewingReport.id}</p>
                <p><strong>Patient:</strong> {getPatientName(viewingReport.patient_id)}</p>
                <p><strong>Test:</strong> {getTestName(viewingReport.test_id)}</p>
                <p><strong>Generated Date:</strong> {formatDate(viewingReport.generated_date)}</p>
                <p>
                  <strong>Status:</strong>{' '}
                  <span className={`badge ${getStatusBadgeClass(viewingReport.status)}`}>
                    {viewingReport.status}
                  </span>
                </p>
                {viewingReport.approved_by && (
                  <p><strong>Approved By:</strong> User #{viewingReport.approved_by}</p>
                )}
              </div>

              <div style={{ borderTop: '1px solid #ddd', paddingTop: '20px' }}>
                <h3 style={{ marginBottom: '12px' }}>Report Content</h3>
                <div style={{
                  padding: '16px',
                  backgroundColor: '#f8f9fa',
                  borderRadius: '4px',
                  whiteSpace: 'pre-wrap',
                  minHeight: '200px'
                }}>
                  {viewingReport.content || 'No content available'}
                </div>
              </div>

              <div className="modal-footer">
                <button className="btn btn-secondary" onClick={handleCloseModal}>
                  Close
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {showCreateModal && (
        <div className="modal-overlay" onClick={handleCloseCreateModal}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Create Report</h2>
              <button className="modal-close" onClick={handleCloseCreateModal}>
                &times;
              </button>
            </div>

            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label htmlFor="patient_id">Patient *</label>
                <select
                  id="patient_id"
                  className="form-control"
                  value={formData.patient_id}
                  onChange={(e) => setFormData({ ...formData, patient_id: parseInt(e.target.value) })}
                  required
                >
                  <option value="">Select Patient</option>
                  {patients.map((patient) => (
                    <option key={patient.id} value={patient.id}>
                      {patient.first_name} {patient.last_name} (ID: {patient.id})
                    </option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="test_id">Test *</label>
                <select
                  id="test_id"
                  className="form-control"
                  value={formData.test_id}
                  onChange={(e) => setFormData({ ...formData, test_id: parseInt(e.target.value) })}
                  required
                >
                  <option value="">Select Test</option>
                  {tests.filter(t => t.status === 'completed').map((test) => (
                    <option key={test.id} value={test.id}>
                      {test.test_name} (ID: {test.id})
                    </option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="content">Report Content *</label>
                <textarea
                  id="content"
                  className="form-control"
                  rows="8"
                  value={formData.content}
                  onChange={(e) => setFormData({ ...formData, content: e.target.value })}
                  placeholder="Enter detailed report content..."
                  required
                ></textarea>
              </div>

              <div className="form-group">
                <label htmlFor="status">Status *</label>
                <select
                  id="status"
                  className="form-control"
                  value={formData.status}
                  onChange={(e) => setFormData({ ...formData, status: e.target.value })}
                  required
                >
                  <option value="pending">Pending</option>
                  <option value="approved">Approved</option>
                </select>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={handleCloseCreateModal}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  Create Report
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default ReportsPage;
