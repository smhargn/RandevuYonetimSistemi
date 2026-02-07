import { useState, useEffect } from 'react';
import { calendarApi } from '../../api/api';
import ConfirmModal from '../../components/common/ConfirmModal';
import './BusinessCalendar.css';

const DAYS_OF_WEEK = [
  { value: 1, label: 'Pazartesi' },
  { value: 2, label: 'Salı' },
  { value: 3, label: 'Çarşamba' },
  { value: 4, label: 'Perşembe' },
  { value: 5, label: 'Cuma' },
  { value: 6, label: 'Cumartesi' },
  { value: 7, label: 'Pazar' },
];

const BusinessCalendar = () => {
  const [workingHours, setWorkingHours] = useState([]);
  const [holidays, setHolidays] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('hours'); // 'hours' or 'holidays'

  // Working hours form state
  const [showHoursModal, setShowHoursModal] = useState(false);
  const [hoursForm, setHoursForm] = useState({
    dayOfWeek: 1,
    startTime: '09:00',
    endTime: '18:00',
    breakStartTime: '',
    breakEndTime: '',
    isClosed: false,
  });

  // Holiday form state
  const [showHolidayModal, setShowHolidayModal] = useState(false);
  const [holidayForm, setHolidayForm] = useState({
    id: null,
    name: '',
    date: '',
    isRecurring: false,
    year: null,
  });

  const [deleteModal, setDeleteModal] = useState({ show: false, type: '', id: null, name: '' });
  const [message, setMessage] = useState({ type: '', text: '' });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [hoursRes, holidaysRes] = await Promise.all([
        calendarApi.getWorkingHours(),
        calendarApi.getHolidays(),
      ]);
      setWorkingHours(hoursRes.data || []);
      setHolidays(holidaysRes.data || []);
    } catch (error) {
      setMessage({ type: 'error', text: 'Veriler yüklenemedi' });
    } finally {
      setLoading(false);
    }
  };

  // Working Hours handlers
  const openHoursModal = (dayOfWeek = 1) => {
    const existing = workingHours.find(h => h.dayOfWeek === dayOfWeek);
    if (existing) {
      setHoursForm({
        dayOfWeek: existing.dayOfWeek,
        startTime: existing.startTime || '09:00',
        endTime: existing.endTime || '18:00',
        breakStartTime: existing.breakStartTime || '',
        breakEndTime: existing.breakEndTime || '',
        isClosed: existing.isClosed || false,
      });
    } else {
      setHoursForm({
        dayOfWeek,
        startTime: '09:00',
        endTime: '18:00',
        breakStartTime: '',
        breakEndTime: '',
        isClosed: false,
      });
    }
    setShowHoursModal(true);
  };

  const closeHoursModal = () => {
    setShowHoursModal(false);
  };

  const saveWorkingHours = async (e) => {
    e.preventDefault();
    try {
      await calendarApi.updateWorkingHours(hoursForm);
      await loadData();
      closeHoursModal();
      setMessage({ type: 'success', text: 'Çalışma saatleri güncellendi' });
    } catch (error) {
      setMessage({ type: 'error', text: error.response?.data?.message || 'İşlem başarısız' });
    }
  };

  const saveAllWorkingHours = async () => {
    try {
      await calendarApi.updateAllWorkingHours(workingHours);
      setMessage({ type: 'success', text: 'Tüm çalışma saatleri güncellendi' });
    } catch (error) {
      setMessage({ type: 'error', text: 'İşlem başarısız' });
    }
  };

  // Holiday handlers
  const openHolidayModal = (holiday = null) => {
    if (holiday) {
      setHolidayForm({
        id: holiday.id,
        name: holiday.name,
        date: holiday.date,
        isRecurring: holiday.isRecurring || false,
        year: holiday.year || null,
      });
    } else {
      setHolidayForm({
        id: null,
        name: '',
        date: '',
        isRecurring: false,
        year: null,
      });
    }
    setShowHolidayModal(true);
  };

  const closeHolidayModal = () => {
    setShowHolidayModal(false);
  };

  const saveHoliday = async (e) => {
    e.preventDefault();
    try {
      const data = {
        name: holidayForm.name,
        date: holidayForm.date,
        isRecurring: holidayForm.isRecurring,
        year: holidayForm.isRecurring ? null : (holidayForm.year || new Date().getFullYear()),
      };

      if (holidayForm.id) {
        await calendarApi.updateHoliday(holidayForm.id, data);
      } else {
        await calendarApi.createHoliday(data);
      }
      await loadData();
      closeHolidayModal();
      setMessage({ type: 'success', text: 'Tatil başarıyla kaydedildi' });
    } catch (error) {
      setMessage({ type: 'error', text: error.response?.data?.message || 'İşlem başarısız' });
    }
  };

  const confirmDeleteHoliday = (holiday) => {
    setDeleteModal({ show: true, type: 'holiday', id: holiday.id, name: holiday.name });
  };

  const handleDelete = async () => {
    try {
      if (deleteModal.type === 'holiday') {
        await calendarApi.deleteHoliday(deleteModal.id);
      }
      await loadData();
      setMessage({ type: 'success', text: 'Başarıyla silindi' });
    } catch (error) {
      setMessage({ type: 'error', text: 'Silme başarısız' });
    } finally {
      setDeleteModal({ show: false, type: '', id: null, name: '' });
    }
  };

  const getDayLabel = (dayOfWeek) => {
    const day = DAYS_OF_WEEK.find(d => d.value === dayOfWeek);
    return day ? day.label : '';
  };

  const getWorkingHoursForDay = (dayOfWeek) => {
    return workingHours.find(h => h.dayOfWeek === dayOfWeek);
  };

  if (loading) {
    return <div className="loading">Yükleniyor...</div>;
  }

  return (
    <div className="business-calendar">
      <div className="calendar-header">
        <h1>Takvim Yönetimi</h1>
        <p>Çalışma saatleri ve tatil günlerini yönetin</p>
      </div>

      {message.text && (
        <div className={`alert alert-${message.type}`}>
          {message.text}
        </div>
      )}

      <div className="calendar-tabs">
        <button
          className={`tab ${activeTab === 'hours' ? 'active' : ''}`}
          onClick={() => setActiveTab('hours')}
        >
          Çalışma Saatleri
        </button>
        <button
          className={`tab ${activeTab === 'holidays' ? 'active' : ''}`}
          onClick={() => setActiveTab('holidays')}
        >
          Tatil Günleri
        </button>
      </div>

      {activeTab === 'hours' && (
        <div className="hours-content">
          <div className="hours-grid">
            {DAYS_OF_WEEK.map((day) => {
              const hours = getWorkingHoursForDay(day.value);
              return (
                <div key={day.value} className="hours-card">
                  <div className="hours-card-header">
                    <h3>{day.label}</h3>
                    <button
                      onClick={() => openHoursModal(day.value)}
                      className="btn-icon"
                      title="Düzenle"
                    >
                      ✏️
                    </button>
                  </div>
                  {hours?.isClosed ? (
                    <p className="hours-closed">Kapalı</p>
                  ) : (
                    <div className="hours-info">
                      <p className="hours-time">
                        🕐 {hours?.startTime || '09:00'} - {hours?.endTime || '18:00'}
                      </p>
                      {hours?.breakStartTime && hours?.breakEndTime && (
                        <p className="hours-break">
                          ☕ Mola: {hours.breakStartTime} - {hours.breakEndTime}
                        </p>
                      )}
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        </div>
      )}

      {activeTab === 'holidays' && (
        <div className="holidays-content">
          <div className="holidays-header">
            <h3>Tatil Günleri</h3>
            <button className="btn btn-primary" onClick={() => openHolidayModal()}>
              + Tatil Ekle
            </button>
          </div>
          {holidays.length === 0 ? (
            <div className="empty-state">
              <p>Henüz tatil günü eklenmemiş</p>
            </div>
          ) : (
            <div className="holidays-list">
              {holidays.map((holiday) => (
                <div key={holiday.id} className="holiday-card">
                  <div className="holiday-icon">🎉</div>
                  <div className="holiday-info">
                    <h4>{holiday.name}</h4>
                    <p className="holiday-date">
                      {new Date(holiday.date).toLocaleDateString('tr-TR', {
                        day: 'numeric',
                        month: 'long',
                        year: 'numeric',
                      })}
                    </p>
                  </div>
                  <div className="holiday-badges">
                    {holiday.isRecurring && (
                      <span className="badge badge-recurring">Her Yıl</span>
                    )}
                  </div>
                  <button
                    onClick={() => confirmDeleteHoliday(holiday)}
                    className="btn-icon btn-icon-danger"
                    title="Sil"
                  >
                    🗑️
                  </button>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Working Hours Modal */}
      {showHoursModal && (
        <div className="modal-overlay" onClick={closeHoursModal}>
          <div className="modal-container" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{getDayLabel(hoursForm.dayOfWeek)} Çalışma Saatleri</h3>
              <button className="modal-close" onClick={closeHoursModal}>×</button>
            </div>
            <form onSubmit={saveWorkingHours} className="modal-body">
              <div className="form-group checkbox-group">
                <label className="checkbox-label">
                  <input
                    type="checkbox"
                    checked={hoursForm.isClosed}
                    onChange={(e) => setHoursForm({ ...hoursForm, isClosed: e.target.checked })}
                  />
                  <span>Bu gün kapalı</span>
                </label>
              </div>

              {!hoursForm.isClosed && (
                <>
                  <div className="form-row">
                    <div className="form-group">
                      <label>Açılış Saati</label>
                      <input
                        type="time"
                        value={hoursForm.startTime}
                        onChange={(e) => setHoursForm({ ...hoursForm, startTime: e.target.value })}
                        className="form-input"
                      />
                    </div>

                    <div className="form-group">
                      <label>Kapanış Saati</label>
                      <input
                        type="time"
                        value={hoursForm.endTime}
                        onChange={(e) => setHoursForm({ ...hoursForm, endTime: e.target.value })}
                        className="form-input"
                      />
                    </div>
                  </div>

                  <div className="form-row">
                    <div className="form-group">
                      <label>Mola Başlangıç</label>
                      <input
                        type="time"
                        value={hoursForm.breakStartTime}
                        onChange={(e) => setHoursForm({ ...hoursForm, breakStartTime: e.target.value })}
                        className="form-input"
                      />
                    </div>

                    <div className="form-group">
                      <label>Mola Bitiş</label>
                      <input
                        type="time"
                        value={hoursForm.breakEndTime}
                        onChange={(e) => setHoursForm({ ...hoursForm, breakEndTime: e.target.value })}
                        className="form-input"
                      />
                    </div>
                  </div>
                </>
              )}

              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={closeHoursModal}>
                  İptal
                </button>
                <button type="submit" className="btn btn-primary">
                  Kaydet
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Holiday Modal */}
      {showHolidayModal && (
        <div className="modal-overlay" onClick={closeHolidayModal}>
          <div className="modal-container" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{holidayForm.id ? 'Tatil Düzenle' : 'Yeni Tatil'}</h3>
              <button className="modal-close" onClick={closeHolidayModal}>×</button>
            </div>
            <form onSubmit={saveHoliday} className="modal-body">
              <div className="form-group">
                <label>Tatil Adı *</label>
                <input
                  type="text"
                  value={holidayForm.name}
                  onChange={(e) => setHolidayForm({ ...holidayForm, name: e.target.value })}
                  required
                  className="form-input"
                  placeholder="Örn: Yılbaşı"
                />
              </div>

              <div className="form-group">
                <label>Tarih *</label>
                <input
                  type="date"
                  value={holidayForm.date}
                  onChange={(e) => setHolidayForm({ ...holidayForm, date: e.target.value })}
                  required
                  className="form-input"
                />
              </div>

              <div className="form-group checkbox-group">
                <label className="checkbox-label">
                  <input
                    type="checkbox"
                    checked={holidayForm.isRecurring}
                    onChange={(e) => setHolidayForm({ ...holidayForm, isRecurring: e.target.checked })}
                  />
                  <span>Her yıl tekrar etsin</span>
                </label>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={closeHolidayModal}>
                  İptal
                </button>
                <button type="submit" className="btn btn-primary">
                  {holidayForm.id ? 'Güncelle' : 'Ekle'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Confirmation Modal */}
      <ConfirmModal
        isOpen={deleteModal.show}
        title="Tatil Sil"
        message={`"${deleteModal.name}" tatilini silmek istediğinizden emin misiniz?`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteModal({ show: false, type: '', id: null, name: '' })}
        confirmText="Evet, Sil"
        type="danger"
      />
    </div>
  );
};

export default BusinessCalendar;
