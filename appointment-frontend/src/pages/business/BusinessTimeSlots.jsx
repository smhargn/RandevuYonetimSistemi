import { useState, useEffect } from 'react';
import { businessApi } from '../../api/api';
import ConfirmModal from '../../components/common/ConfirmModal';
import './BusinessTimeSlots.css';

const BusinessTimeSlots = () => {
  const [slots, setSlots] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [error, setError] = useState('');
  const [deleteModal, setDeleteModal] = useState({ show: false, id: null, date: '' });
  const [message, setMessage] = useState({ type: '', text: '' });

  const [formData, setFormData] = useState({
    date: '',
    startTime: '',
    endTime: '',
    capacity: 1,
  });

  useEffect(() => {
    loadSlots();
  }, []);

  const loadSlots = async () => {
    try {
      setLoading(true);
      const response = await businessApi.getTimeSlots();
      setSlots(response.data || []);
    } catch (err) {
      setError('Randevu saatleri yüklenirken hata oluştu');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateSlot = async (e) => {
    e.preventDefault();
    try {
      await businessApi.createTimeSlot(formData);
      setShowForm(false);
      setFormData({ date: '', startTime: '', endTime: '', capacity: 1 });
      setMessage({ type: 'success', text: 'Randevu saati başarıyla oluşturuldu' });
      loadSlots();
    } catch (err) {
      setMessage({ type: 'error', text: err.response?.data?.message || 'Randevu saati oluşturulamadı' });
    }
  };

  const confirmDeleteSlot = (slot) => {
    setDeleteModal({
      show: true,
      id: slot.id,
      date: new Date(slot.date).toLocaleDateString('tr-TR'),
      time: `${slot.startTime} - ${slot.endTime}`
    });
  };

  const handleDeleteSlot = async () => {
    try {
      await businessApi.deleteTimeSlot(deleteModal.id);
      setMessage({ type: 'success', text: 'Randevu saati silindi' });
      loadSlots();
    } catch (err) {
      setMessage({ type: 'error', text: 'Randevu saati silinemedi' });
    } finally {
      setDeleteModal({ show: false, id: null, date: '', time: '' });
    }
  };

  // Group slots by date
  const groupedSlots = slots.reduce((acc, slot) => {
    const date = slot.date;
    if (!acc[date]) {
      acc[date] = [];
    }
    acc[date].push(slot);
    return acc;
  }, {});

  // Sort dates
  const sortedDates = Object.keys(groupedSlots).sort();

  const getAvailabilityColor = (available, capacity) => {
    if (available === 0) return '#ef4444';
    if (available < capacity / 2) return '#f59e0b';
    return '#22c55e';
  };

  if (loading) {
    return <div className="loading">Yükleniyor...</div>;
  }

  return (
    <div className="business-timeslots">
      <div className="timeslots-header">
        <div>
          <h1>Randevu Saatleri</h1>
          <p>Randevu saatlerini oluşturun ve yönetin</p>
        </div>
        <button onClick={() => setShowForm(!showForm)} className="btn btn-primary">
          {showForm ? 'İptal' : '+ Yeni Saat Ekle'}
        </button>
      </div>

      {message.text && (
        <div className={`alert alert-${message.type}`}>
          {message.text}
        </div>
      )}

      {showForm && (
        <form onSubmit={handleCreateSlot} className="slot-form-container">
          <h3>Yeni Randevu Saati</h3>
          <div className="form-row">
            <div className="form-group">
              <label>Tarih *</label>
              <input
                type="date"
                value={formData.date}
                onChange={(e) => setFormData({ ...formData, date: e.target.value })}
                required
                min={new Date().toISOString().split('T')[0]}
              />
            </div>
            <div className="form-group">
              <label>Başlangıç Saati *</label>
              <input
                type="time"
                value={formData.startTime}
                onChange={(e) => setFormData({ ...formData, startTime: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Bitiş Saati *</label>
              <input
                type="time"
                value={formData.endTime}
                onChange={(e) => setFormData({ ...formData, endTime: e.target.value })}
                required
              />
            </div>
            <div className="form-group">
              <label>Kapasite *</label>
              <input
                type="number"
                min="1"
                value={formData.capacity}
                onChange={(e) => setFormData({ ...formData, capacity: parseInt(e.target.value) })}
                required
              />
            </div>
            <button type="submit" className="btn btn-success">Kaydet</button>
          </div>
        </form>
      )}

      {sortedDates.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon">⏰</div>
          <p>Henüz randevu saati eklenmemiş</p>
          <button onClick={() => setShowForm(true)} className="btn btn-primary">
            İlk Saati Ekle
          </button>
        </div>
      ) : (
        <div className="slots-by-date">
          {sortedDates.map((date) => (
            <div key={date} className="date-group">
              <h3 className="date-title">
                {new Date(date).toLocaleDateString('tr-TR', {
                  weekday: 'long',
                  year: 'numeric',
                  month: 'long',
                  day: 'numeric'
                })}
              </h3>
              <div className="slots-grid">
                {groupedSlots[date].map((slot) => (
                  <div key={slot.id} className="slot-card">
                    <div className="slot-header">
                      <span className="slot-time">{slot.startTime} - {slot.endTime}</span>
                      <button
                        onClick={() => confirmDeleteSlot(slot)}
                        className="btn-icon btn-delete"
                        title="Sil"
                      >
                        ✕
                      </button>
                    </div>
                    <div className="slot-body">
                      <div className="slot-capacity-info">
                        <div
                          className="capacity-indicator"
                          style={{
                            backgroundColor: getAvailabilityColor(slot.availableSlots, slot.capacity) + '30',
                            color: getAvailabilityColor(slot.availableSlots, slot.capacity)
                          }}
                        >
                          {slot.availableSlots} / {slot.capacity} müsait
                        </div>
                      </div>
                      <div className="slot-progress">
                        <div
                          className="slot-progress-bar"
                          style={{
                            width: `${((slot.capacity - slot.availableSlots) / slot.capacity) * 100}%`,
                            backgroundColor: getAvailabilityColor(slot.availableSlots, slot.capacity)
                          }}
                        />
                      </div>
                      {slot.bookedCount > 0 && (
                        <div className="slot-booked-info">
                          {slot.bookedCount} randevu alındı
                        </div>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          ))}
        </div>
      )}

      <ConfirmModal
        isOpen={deleteModal.show}
        title="Randevu Saatini Sil"
        message={`${deleteModal.date} tarihli ${deleteModal.time} saatini silmek istediğinizden emin misiniz?`}
        onConfirm={handleDeleteSlot}
        onCancel={() => setDeleteModal({ show: false, id: null, date: '', time: '' })}
        confirmText="Evet, Sil"
        type="danger"
      />
    </div>
  );
};

export default BusinessTimeSlots;
