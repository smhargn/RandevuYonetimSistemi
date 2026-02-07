import { useState, useEffect } from 'react';
import { Calendar, Clock, MapPin, NotepadText, AlertCircle, X, ChevronRight } from 'lucide-react';
import { Link } from 'react-router-dom';
import { userApi } from '../../api/api';
import StatusBadge from '../../components/common/StatusBadge';
import ConfirmModal from '../../components/common/ConfirmModal';
import './UserAppointments.css';

const UserAppointments = () => {
  const [appointments, setAppointments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [cancelModal, setCancelModal] = useState({ show: false, id: null, details: '' });

  useEffect(() => {
    loadAppointments();
  }, []);

  const loadAppointments = async () => {
    try {
      const response = await userApi.getAppointments();
      setAppointments(response.data?.content || []);
    } catch (err) {
      setError('Randevular yüklenirken hata oluştu');
    } finally {
      setLoading(false);
    }
  };

  const confirmCancel = (appointment) => {
    setCancelModal({
      show: true,
      id: appointment.id,
      details: `${appointment.businessName} - ${new Date(appointment.slotDate).toLocaleDateString('tr-TR')} ${appointment.slotStartTime}`
    });
  };

  const handleCancel = async () => {
    try {
      await userApi.cancelAppointment(cancelModal.id);
      loadAppointments();
    } catch (err) {
      setError('Randevu iptal edilemedi');
    } finally {
      setCancelModal({ show: false, id: null, details: '' });
    }
  };

  const groupedAppointments = {
    upcoming: appointments.filter(a => a.status === 'PENDING' || a.status === 'CONFIRMED'),
    past: appointments.filter(a => a.status === 'CANCELLED' || new Date(a.slotDate) < new Date()),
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
    <div className="user-appointments fade-in">
      {/* Header */}
      <div className="appointments-header">
        <div className="header-icon">
          <Calendar size={28} strokeWidth={2} />
        </div>
        <div className="header-text">
          <h1>Randevularım</h1>
          <p>Geçmiş ve gelecek randevularınızı görüntüleyin</p>
        </div>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {appointments.length === 0 ? (
        <div className="empty-state">
          <Calendar size={64} strokeWidth={1.5} className="empty-icon" />
          <h3>Henüz randevunuz yok</h3>
          <p>İlk randevunuzu oluşturmak için butona tıklayın.</p>
          <Link to="/user/dashboard/book-appointment" className="btn btn-primary">
            Randevu Al
          </Link>
        </div>
      ) : (
        <>
          {/* Upcoming Appointments */}
          {groupedAppointments.upcoming.length > 0 && (
            <div className="appointments-section">
              <div className="section-header">
                <h2 className="section-title">Gelecek Randevular</h2>
                <span className="section-count">{groupedAppointments.upcoming.length}</span>
              </div>
              <div className="appointments-list">
                {groupedAppointments.upcoming.map((apt) => (
                  <div key={apt.id} className={`appointment-card status-${apt.status.toLowerCase()}`}>
                    <div className="appointment-main">
                      <div className="business-info">
                        <div className="business-icon">
                          <MapPin size={20} strokeWidth={2} />
                        </div>
                        <div>
                          <h3>{apt.businessName}</h3>
                          {apt.businessCode && <span className="business-code">Kod: {apt.businessCode}</span>}
                        </div>
                      </div>
                      <StatusBadge status={apt.status} />
                    </div>

                    <div className="appointment-details">
                      <div className="detail-item">
                        <Calendar size={16} strokeWidth={2} className="detail-icon" />
                        <span>{new Date(apt.slotDate).toLocaleDateString('tr-TR', {
                          weekday: 'long',
                          year: 'numeric',
                          month: 'long',
                          day: 'numeric'
                        })}</span>
                      </div>
                      <div className="detail-item">
                        <Clock size={16} strokeWidth={2} className="detail-icon" />
                        <span>{apt.slotStartTime} - {apt.slotEndTime}</span>
                      </div>
                      {apt.notes && (
                        <div className="detail-item detail-notes">
                          <NotepadText size={16} strokeWidth={2} className="detail-icon" />
                          <span>{apt.notes}</span>
                        </div>
                      )}
                    </div>

                    {apt.status === 'PENDING' && (
                      <div className="appointment-footer">
                        <div className="pending-hint">
                          <AlertCircle size={16} strokeWidth={2} />
                          <span>Randevunuz onay bekliyor</span>
                        </div>
                        <button
                          onClick={() => confirmCancel(apt)}
                          className="btn btn-cancel"
                        >
                          <X size={16} strokeWidth={2} />
                          İptal Et
                        </button>
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </div>
          )}

          {/* Past/Cancelled Appointments */}
          {groupedAppointments.past.length > 0 && (
            <details className="appointments-section past-section">
              <summary className="section-header section-header-past">
                <h2 className="section-title">Geçmiş Randevular</h2>
                <span className="section-count">{groupedAppointments.past.length}</span>
                <ChevronRight size={20} strokeWidth={2} className="expand-icon" />
              </summary>
              <div className="appointments-list">
                {groupedAppointments.past.map((apt) => (
                  <div key={apt.id} className={`appointment-card ${apt.status === 'CANCELLED' ? 'cancelled' : 'past'}`}>
                    <div className="appointment-main">
                      <div className="business-info">
                        <div className="business-icon past">
                          <MapPin size={18} strokeWidth={2} />
                        </div>
                        <div>
                          <h3>{apt.businessName}</h3>
                        </div>
                      </div>
                      <StatusBadge status={apt.status} />
                    </div>
                    <div className="appointment-details">
                      <div className="detail-item">
                        <Calendar size={14} strokeWidth={2} className="detail-icon" />
                        <span>{new Date(apt.slotDate).toLocaleDateString('tr-TR')}</span>
                      </div>
                      <div className="detail-item">
                        <Clock size={14} strokeWidth={2} className="detail-icon" />
                        <span>{apt.slotStartTime} - {apt.slotEndTime}</span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            </details>
          )}
        </>
      )}

      <ConfirmModal
        isOpen={cancelModal.show}
        title="Randevu İptali"
        message={`${cancelModal.details} randevusunu iptal etmek istediğinizden emin misiniz?`}
        onConfirm={handleCancel}
        onCancel={() => setCancelModal({ show: false, id: null, details: '' })}
        confirmText="Evet, İptal Et"
        type="warning"
      />
    </div>
  );
};

export default UserAppointments;
