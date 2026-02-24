import React, { useState, useEffect } from 'react';
import { testAPI, sampleAPI, patientAPI } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';
import { handleApiError, formatDate, getStatusBadgeClass } from '../utils/helpers';

const TestsPage = () => {
  const [tests, setTests] = useState([]);
  const [samples, setSamples] = useState([]);
  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [editingTest, setEditingTest] = useState(null);
  const [formData, setFormData] = useState({
    sample_id: '',
    test_name: '',
    test_date: '',
    status: 'pending',
    result: '',
    notes: '',
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setLoading(true);
      const [testsRes, samplesRes, patientsRes] = await Promise.all([
        testAPI.getAll(),
        sampleAPI.getAll(),
        patientAPI.getAll(),
      ]);
      setTests(testsRes.data);
      setSamples(samplesRes.data);
      setPatients(patientsRes.data);
      setError('');
    } catch (err) {
      setError(handleApiError(err));
    } finally {
      setLoading(false);
    }
  };

  const handleOpenModal = (test = null) => {
    if (test) {
      setEditingTest(test);
      setFormData({
        sample_id: test.sample_id,
        test_name: test.test_name,
        test_date: test.test_date.split('T')[0],
        status: test.status,
        result: test.result || '',
        notes: test.notes || '',
      });
    } else {
      setEditingTest(null);
      setFormData({
        sample_id: '',
        test_name: '',
        test_date: new Date().toISOString().split('T')[0],
        status: 'pending',
        result: '',
        notes: '',
      });
    }
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingTest(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      if (editingTest) {
        await testAPI.update(editingTest.id, formData);
      } else {
        await testAPI.create(formData);
      }
      await loadData();
      handleCloseModal();
    } catch (err) {
      setError(handleApiError(err));
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this test?')) {
      return;
    }

    try {
      await testAPI.delete(id);
      await loadData();
    } catch (err) {
      setError(handleApiError(err));
    }
  };

  const getSampleInfo = (sampleId) => {
    const sample = samples.find((s) => s.id === sampleId);
    if (!sample) return 'Unknown';

    const patient = patients.find((p) => p.id === sample.patient_id);
    const patientName = patient ? `${patient.first_name} ${patient.last_name}` : 'Unknown';

    return `${sample.sample_type} (${patientName})`;
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="container">
      <div className="page-header">
        <h1>Tests</h1>
        <button className="btn btn-primary" onClick={() => handleOpenModal()}>
          Add Test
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
                <th>Sample</th>
                <th>Test Name</th>
                <th>Test Date</th>
                <th>Status</th>
                <th>Result</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {tests.length === 0 ? (
                <tr>
                  <td colSpan="7" style={{ textAlign: 'center', padding: '40px' }}>
                    No tests found. Click "Add Test" to create one.
                  </td>
                </tr>
              ) : (
                tests.map((test) => (
                  <tr key={test.id}>
                    <td>{test.id}</td>
                    <td>{getSampleInfo(test.sample_id)}</td>
                    <td>{test.test_name}</td>
                    <td>{formatDate(test.test_date)}</td>
                    <td>
                      <span className={`badge ${getStatusBadgeClass(test.status)}`}>
                        {test.status}
                      </span>
                    </td>
                    <td>{test.result || '-'}</td>
                    <td>
                      <button
                        className="btn btn-primary btn-small"
                        onClick={() => handleOpenModal(test)}
                      >
                        Edit
                      </button>
                      <button
                        className="btn btn-danger btn-small"
                        onClick={() => handleDelete(test.id)}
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

      {showModal && (
        <div className="modal-overlay" onClick={handleCloseModal}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>{editingTest ? 'Edit Test' : 'Add Test'}</h2>
              <button className="modal-close" onClick={handleCloseModal}>
                &times;
              </button>
            </div>

            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label htmlFor="sample_id">Sample *</label>
                <select
                  id="sample_id"
                  className="form-control"
                  value={formData.sample_id}
                  onChange={(e) => setFormData({ ...formData, sample_id: parseInt(e.target.value) })}
                  required
                >
                  <option value="">Select Sample</option>
                  {samples.map((sample) => (
                    <option key={sample.id} value={sample.id}>
                      {getSampleInfo(sample.id)} - ID: {sample.id}
                    </option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="test_name">Test Name *</label>
                <select
                  id="test_name"
                  className="form-control"
                  value={formData.test_name}
                  onChange={(e) => setFormData({ ...formData, test_name: e.target.value })}
                  required
                >
                  <option value="">Select Test</option>
                  <option value="Complete Blood Count">Complete Blood Count (CBC)</option>
                  <option value="Basic Metabolic Panel">Basic Metabolic Panel</option>
                  <option value="Lipid Panel">Lipid Panel</option>
                  <option value="Liver Function Test">Liver Function Test</option>
                  <option value="Thyroid Function Test">Thyroid Function Test</option>
                  <option value="Urinalysis">Urinalysis</option>
                  <option value="Culture Test">Culture Test</option>
                  <option value="PCR Test">PCR Test</option>
                  <option value="Other">Other</option>
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="test_date">Test Date *</label>
                <input
                  type="date"
                  id="test_date"
                  className="form-control"
                  value={formData.test_date}
                  onChange={(e) => setFormData({ ...formData, test_date: e.target.value })}
                  required
                />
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
                  <option value="in_progress">In Progress</option>
                  <option value="completed">Completed</option>
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="result">Result</label>
                <textarea
                  id="result"
                  className="form-control"
                  rows="3"
                  value={formData.result}
                  onChange={(e) => setFormData({ ...formData, result: e.target.value })}
                  placeholder="Enter test results here..."
                ></textarea>
              </div>

              <div className="form-group">
                <label htmlFor="notes">Notes</label>
                <textarea
                  id="notes"
                  className="form-control"
                  rows="2"
                  value={formData.notes}
                  onChange={(e) => setFormData({ ...formData, notes: e.target.value })}
                ></textarea>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={handleCloseModal}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  {editingTest ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default TestsPage;
