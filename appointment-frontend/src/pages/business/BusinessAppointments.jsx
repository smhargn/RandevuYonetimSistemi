import { useState, useEffect } from 'react';
import { Calendar, Clock, Phone, NotepadText, User, CheckCircle2, X, Filter } from 'lucide-react';
import { businessApi } from '../../api/api';
import StatusBadge from '../../components/common/StatusBadge';
import ConfirmModal from '../../components/common/ConfirmModal';
import './BusinessAppointments.css';

const BusinessAppointments = () => {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showDetailModal, setShowDetailModal] = useState(false);
  const [selectedAppointment, setSelectedAppointment] = useState(null);
  const [filterStatus, setFilterStatus] = useState('all');

  useEffect(() => {
    loadAppointments();
  }, []);

  const loadAppointments = async () => {
    try {
      setLoading(true);
      const response = await businessApi.getAppointments({ page: 0, size: 100, sortBy: 'createdAt', sortDir: 'desc' });
      setAppointments(response.data.content || response.data);
    } catch (err) {
      setError('Randevular yüklenirken hata oluştu');
    } finally {
      setLoading(false);
    }
  };

  const handleUpdateStatus = async (appointmentId, status) => {
    try {
      await businessApi.updateAppointmentStatus(appointmentId, status);
      loadAppointments();
    } catch (err) {
      setError('Durum güncellenemedi');
    }
  };

  const openDetailModal = (appointment) => {
    setSelectedAppointment(appointment);
    setShowDetailModal(true);
  };

  const filteredAppointments = filterStatus === 'all'
    ? appointments
    : appointments.filter(a => a.status === filterStatus);

  const statusCounts = {
    all: appointments.length,
    PENDING: appointments.filter(a => a.status === 'PENDING').length,
    CONFIRMED: appointments.filter(a => a.status === 'CONFIRMED').length,
    CANCELLED: appointments.filter(a => a.status === 'CANCELLED').length,
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner"></div>
        <p>Yükleniyor...</p>
      </div>
    );
  }

  return (
    <div className="business-appointments fade-in">
      {/* Header */}
      <div className="appointments-header">
        <div className="header-title-group">
          <div className="header-icon">
            <Calendar size={24} strokeWidth={2} />
          </div>
          <div>
            <h1>Randevular</h1>
            <p>Tüm randevuları görüntüleyin ve yönetin</p>
          </div>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {/* Filter Tabs */}
      <div className="filter-tabs">
        <button
          className={`filter-tab ${filterStatus === 'all' ? 'active' : ''}`}
          onClick={() => setFilterStatus('all')}
        >
          Tümü
          <span className="tab-count">{statusCounts.all}</span>
        </button>
        <button
          className={`filter-tab ${filterStatus === 'PENDING' ? 'active' : ''}`}
          onClick={() => setFilterStatus('PENDING')}
        >
          Bekleyen
          <span className="tab-count">{statusCounts.PENDING}</span>
        </button>
        <button
          className={`filter-tab ${filterStatus === 'CONFIRMED' ? 'active' : ''}`}
          onClick={() => setFilterStatus('CONFIRMED')}
        >
          Onaylanan
          <span className="tab-count">{statusCounts.CONFIRMED}</span>
        </button>
        <button
          className={`filter-tab ${filterStatus === 'CANCELLED' ? 'active' : ''}`}
          onClick={() => setFilterStatus('CANCELLED')}
        >
          İptal
          <span className="tab-count">{statusCounts.CANCELLED}</span>
        </button>
      </div>

      {/* Appointments List */}
      {filteredAppointments.length === 0 ? (
        <div className="empty-state">
          <Calendar size={64} strokeWidth={1.5} className="empty-icon" />
          <h3>Henüz randevu yok</h3>
          <p>Randevu saatleri oluşturarak müşterilerinizin rezervasyon yapmasını sağlayın.</p>
        </div>
      ) : (
        <div className="appointments-list">
          {filteredAppointments.map((apt) => (
            <div key={apt.id} className={`appointment-card status-${apt.status.toLowerCase()}`}>
              <div className="appointment-main">
                <div className="appointment-avatar">
                  <User size={20} strokeWidth={2} />
                </div>
                <div className="appointment-info">
                  <h3>{apt.userName || 'Misafir'}</h3>
                  <div className="appointment-meta">
                    <span className="meta-item">
                      <Calendar size={14} strokeWidth={2} />
                      {new Date(apt.slotDate).toLocaleDateString('tr-TR', {
                        day: 'numeric',
                        month: 'long',
                        year: 'numeric'
                      })}
                    </span>
                    <span className="meta-item">
                      <Clock size={14} strokeWidth={2} />
                      {apt.slotStartTime} - {apt.slotEndTime}
                    </span>
                    {apt.userPhone && (
                      <span className="meta-item">
                        <Phone size={14} strokeWidth={2} />
                        {apt.userPhone}
                      </span>
                    )}
                  </div>
                  {apt.notes && (
                    <div className="appointment-notes">
                      <NotepadText size={14} strokeWidth={2} />
                      <span>{apt.notes}</span>
                    </div>
                  )}
                </div>
              </div>
              <div className="appointment-actions">
                <StatusBadge status={apt.status} />
                {apt.status === 'PENDING' && (
                  <div className="action-buttons">
                    <button
                      onClick={() => handleUpdateStatus(apt.id, 'CONFIRMED')}
                      className="btn-action btn-confirm"
                      title="Onayla"
                    >
                      <CheckCircle2 size={18} strokeWidth={2} />
                    </button>
                    <button
                      onClick={() => handleUpdateStatus(apt.id, 'CANCELLED')}
                      className="btn-action btn-cancel"
                      title="İptal"
                    >
                      <X size={18} strokeWidth={2} />
                    </button>
                  </div>
                )}
                {apt.status === 'CONFIRMED' && (
                  <button
                    onClick={() => handleUpdateStatus(apt.id, 'CANCELLED')}
                    className="btn-action btn-cancel"
                    title="İptal"
                  >
                    <X size={18} strokeWidth={2} />
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default BusinessAppointments;
