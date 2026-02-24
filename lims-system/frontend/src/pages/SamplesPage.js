import React, { useState, useEffect } from 'react';
import { sampleAPI, patientAPI } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';
import { handleApiError, formatDate, getStatusBadgeClass } from '../utils/helpers';

const SamplesPage = () => {
  const [samples, setSamples] = useState([]);
  const [patients, setPatients] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [editingSample, setEditingSample] = useState(null);
  const [formData, setFormData] = useState({
    patient_id: '',
    sample_type: '',
    collection_date: '',
    status: 'collected',
    notes: '',
  });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      setLoading(true);
      const [samplesRes, patientsRes] = await Promise.all([
        sampleAPI.getAll(),
        patientAPI.getAll(),
      ]);
      setSamples(samplesRes.data);
      setPatients(patientsRes.data);
      setError('');
    } catch (err) {
      setError(handleApiError(err));
    } finally {
      setLoading(false);
    }
  };

  const handleOpenModal = (sample = null) => {
    if (sample) {
      setEditingSample(sample);
      setFormData({
        patient_id: sample.patient_id,
        sample_type: sample.sample_type,
        collection_date: sample.collection_date.split('T')[0],
        status: sample.status,
        notes: sample.notes || '',
      });
    } else {
      setEditingSample(null);
      setFormData({
        patient_id: '',
        sample_type: '',
        collection_date: new Date().toISOString().split('T')[0],
        status: 'collected',
        notes: '',
      });
    }
    setShowModal(true);
  };

  const handleCloseModal = () => {
    setShowModal(false);
    setEditingSample(null);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      if (editingSample) {
        await sampleAPI.update(editingSample.id, formData);
      } else {
        await sampleAPI.create(formData);
      }
      await loadData();
      handleCloseModal();
    } catch (err) {
      setError(handleApiError(err));
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this sample?')) {
      return;
    }

    try {
      await sampleAPI.delete(id);
      await loadData();
    } catch (err) {
      setError(handleApiError(err));
    }
  };

  const getPatientName = (patientId) => {
    const patient = patients.find((p) => p.id === patientId);
    return patient ? `${patient.first_name} ${patient.last_name}` : 'Unknown';
  };

  if (loading) return <LoadingSpinner />;

  return (
    <div className="container">
      <div className="page-header">
        <h1>Samples</h1>
        <button className="btn btn-primary" onClick={() => handleOpenModal()}>
          Add Sample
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
                <th>Sample Type</th>
                <th>Collection Date</th>
                <th>Status</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {samples.length === 0 ? (
                <tr>
                  <td colSpan="6" style={{ textAlign: 'center', padding: '40px' }}>
                    No samples found. Click "Add Sample" to create one.
                  </td>
                </tr>
              ) : (
                samples.map((sample) => (
                  <tr key={sample.id}>
                    <td>{sample.id}</td>
                    <td>{getPatientName(sample.patient_id)}</td>
                    <td>{sample.sample_type}</td>
                    <td>{formatDate(sample.collection_date)}</td>
                    <td>
                      <span className={`badge ${getStatusBadgeClass(sample.status)}`}>
                        {sample.status}
                      </span>
                    </td>
                    <td>
                      <button
                        className="btn btn-primary btn-small"
                        onClick={() => handleOpenModal(sample)}
                      >
                        Edit
                      </button>
                      <button
                        className="btn btn-danger btn-small"
                        onClick={() => handleDelete(sample.id)}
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
              <h2>{editingSample ? 'Edit Sample' : 'Add Sample'}</h2>
              <button className="modal-close" onClick={handleCloseModal}>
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
                <label htmlFor="sample_type">Sample Type *</label>
                <select
                  id="sample_type"
                  className="form-control"
                  value={formData.sample_type}
                  onChange={(e) => setFormData({ ...formData, sample_type: e.target.value })}
                  required
                >
                  <option value="">Select Sample Type</option>
                  <option value="Blood">Blood</option>
                  <option value="Urine">Urine</option>
                  <option value="Stool">Stool</option>
                  <option value="Tissue">Tissue</option>
                  <option value="Swab">Swab</option>
                  <option value="Other">Other</option>
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="collection_date">Collection Date *</label>
                <input
                  type="date"
                  id="collection_date"
                  className="form-control"
                  value={formData.collection_date}
                  onChange={(e) => setFormData({ ...formData, collection_date: e.target.value })}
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
                  <option value="collected">Collected</option>
                  <option value="received">Received</option>
                  <option value="processing">Processing</option>
                  <option value="analyzed">Analyzed</option>
                </select>
              </div>

              <div className="form-group">
                <label htmlFor="notes">Notes</label>
                <textarea
                  id="notes"
                  className="form-control"
                  rows="3"
                  value={formData.notes}
                  onChange={(e) => setFormData({ ...formData, notes: e.target.value })}
                ></textarea>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={handleCloseModal}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  {editingSample ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default SamplesPage;
