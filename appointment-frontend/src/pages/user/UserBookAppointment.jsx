import { useState, useEffect, useCallback } from 'react';
import { Calendar, MapPin, Phone, Search, Clock, X, Check, Info } from 'lucide-react';
import { useAuth } from '../../contexts/AuthContext';
import { userApi, publicApi } from '../../api/api';
import './UserBookAppointment.css';

const UserBookAppointment = () => {
  const { user } = useAuth();
  const [businessCode, setBusinessCode] = useState('');
  const [business, setBusiness] = useState(null);
  const [slots, setSlots] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [bookingSlot, setBookingSlot] = useState(null);
  const [notes, setNotes] = useState('');

  // Login sırasında girilen işletme kodu
  const savedBusinessCode = user?.businessCode || localStorage.getItem('userBusinessCode');
  const hasBusinessCode = !!savedBusinessCode;

  const loadBusinessData = useCallback(async (code) => {
    try {
      setLoading(true);
      const [businessRes, slotsRes] = await Promise.all([
        publicApi.getBusinessByCode(code),
        userApi.getAvailableSlots(code),
      ]);
      setBusiness(businessRes.data);
      setSlots(slotsRes.data || []);
    } catch (err) {
      setError('Veriler yüklenirken hata oluştu');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    // Eğer kullanıcı işletme kodu ile girdiyse otomatik yükle
    if (savedBusinessCode && businessCode === '') {
      setBusinessCode(savedBusinessCode);
      loadBusinessData(savedBusinessCode);
    }
  }, [savedBusinessCode, loadBusinessData, businessCode]);

  const handleEnterBusinessCode = async () => {
    if (!businessCode.trim()) {
      setError('İş yeri kodu giriniz');
      return;
    }

    setLoading(true);
    setError('');

    try {
      await loadBusinessData(businessCode);
    } catch (err) {
      setError('İş yeri bulunamadı veya kod geçersiz');
    } finally {
      setLoading(false);
    }
  };

  const handleBookAppointment = (slot) => {
    setBookingSlot(slot);
    setNotes('');
  };

  const confirmBooking = async () => {
    try {
      await userApi.bookAppointment({
        businessCode: businessCode,
        timeSlotId: bookingSlot.id,
        notes: notes,
      });
      setBookingSlot(null);
      loadBusinessData(businessCode);
    } catch (err) {
      setError(err.response?.data?.message || 'Randevu alınamadı');
    }
  };

  const groupSlotsByDate = (slots) => {
    return slots.reduce((acc, slot) => {
      const date = slot.date;
      if (!acc[date]) {
        acc[date] = [];
      }
      acc[date].push(slot);
      return acc;
    }, {});
  };

  const groupedSlots = groupSlotsByDate(slots);
  const sortedDates = Object.keys(groupedSlots).sort();

  return (
    <div className="user-book-appointment fade-in">
      {/* Header */}
      <div className="booking-header">
        <div className="header-icon">
          <Calendar size={28} strokeWidth={2} />
        </div>
        <div className="header-text">
          <h1>Randevu Al</h1>
          <p>Müsait randevu saatlerini görüntüleyin ve rezervasyon yapın</p>
        </div>
      </div>

      {error && <div className="alert alert-error"><Info size={18} strokeWidth={2} /> {error}</div>}

      {/* Business Code Input */}
      {!hasBusinessCode && (
        <div className="business-code-card">
          <div className="card-title">
            <Search size={20} strokeWidth={2} />
            <h2>İşletme Kodu</h2>
          </div>
          <div className="code-input-group">
            <input
              type="text"
              value={businessCode}
              onChange={(e) => setBusinessCode(e.target.value.toUpperCase())}
              placeholder="ÖRN: ABC123"
              maxLength={20}
              className="code-input"
              onKeyPress={(e) => e.key === 'Enter' && handleEnterBusinessCode()}
            />
            <button
              onClick={handleEnterBusinessCode}
              className="btn btn-primary"
              disabled={loading}
            >
              {loading ? <span className="spinner-small"></span> : <Search size={18} strokeWidth={2} />}
              {loading ? 'Yükleniyor...' : 'Sorgula'}
            </button>
          </div>
          <p className="hint">
            <Info size={14} strokeWidth={2} />
            İşletmeden aldığınız kodu girerek randevu saatlerini görebilirsiniz
          </p>
        </div>
      )}

      {/* Business Info */}
      {business && (
        <div className="business-info-card">
          <div className="business-info-header">
            <div className="business-icon">
              <MapPin size={24} strokeWidth={2} />
            </div>
            <div>
              <h2>{business.name}</h2>
              {business.description && <p>{business.description}</p>}
            </div>
          </div>
          {(business.address || business.phone) && (
            <div className="business-details">
              {business.address && (
                <p className="business-address">
                  <MapPin size={16} strokeWidth={2} />
                  {business.address}
                </p>
              )}
              {business.phone && (
                <p className="business-phone">
                  <Phone size={16} strokeWidth={2} />
                  {business.phone}
                </p>
              )}
            </div>
          )}
        </div>
      )}

      {/* Available Slots */}
      {slots.length > 0 && (
        <div className="slots-section">
          <div className="section-title">
            <Clock size={20} strokeWidth={2} />
            <h2>Müsait Randevu Saatleri</h2>
          </div>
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
                  <div key={slot.id} className={`slot-card ${slot.availableSlots <= 0 ? 'slot-full' : ''}`}>
                    <div className="slot-time">
                      <Clock size={16} strokeWidth={2} />
                      <span>{slot.startTime} - {slot.endTime}</span>
                    </div>
                    <div className="slot-capacity">
                      <div className="capacity-bar">
                        <div
                          className="capacity-fill"
                          style={{
                            width: `${((slot.capacity - slot.availableSlots) / slot.capacity) * 100}%`,
                          }}
                        />
                      </div>
                      <span className="capacity-text">
                        <strong>{slot.availableSlots}</strong> / {slot.capacity}
                      </span>
                    </div>
                    <button
                      onClick={() => handleBookAppointment(slot)}
                      className="btn btn-book"
                      disabled={slot.availableSlots <= 0 || loading}
                    >
                      {slot.availableSlots <= 0 ? 'Dolu' : <>
                        <Calendar size={16} strokeWidth={2} />
                        Randevu Al
                      </>}
                    </button>
                  </div>
                ))}
              </div>
            </div>
          ))}
        </div>
      )}

      {business && slots.length === 0 && !loading && (
        <div className="empty-state">
          <Calendar size={64} strokeWidth={1.5} className="empty-icon" />
          <h3>Müsait Randevu Yok</h3>
          <p>Şu anda müsait randevu saati bulunmuyor. Daha sonra tekrar kontrol edin.</p>
        </div>
      )}

      {/* Booking Confirmation Modal */}
      {bookingSlot && (
        <div className="modal-overlay" onClick={() => setBookingSlot(null)}>
          <div className="modal-container" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Randevu Onayı</h2>
              <button onClick={() => setBookingSlot(null)} className="modal-close">
                <X size={20} strokeWidth={2} />
              </button>
            </div>
            <div className="modal-body">
              <div className="booking-summary">
                <div className="business-icon-small">
                  <MapPin size={20} strokeWidth={2} />
                </div>
                <div>
                  <h3>{business?.name}</h3>
                  <div className="booking-details">
                    <div className="detail-row">
                      <Calendar size={16} strokeWidth={2} />
                      <span>{new Date(bookingSlot.date).toLocaleDateString('tr-TR', {
                        weekday: 'long',
                        year: 'numeric',
                        month: 'long',
                        day: 'numeric'
                      })}</span>
                    </div>
                    <div className="detail-row">
                      <Clock size={16} strokeWidth={2} />
                      <span>{bookingSlot.startTime} - {bookingSlot.endTime}</span>
                    </div>
                  </div>
                </div>
              </div>
              <div className="form-group">
                <label>
                  <Info size={16} strokeWidth={2} />
                  Not (Opsiyonel)
                </label>
                <textarea
                  value={notes}
                  onChange={(e) => setNotes(e.target.value)}
                  placeholder="Randevu ile ilgili notlarınız..."
                  rows="3"
                  className="form-textarea"
                />
              </div>
            </div>
            <div className="modal-footer">
              <button onClick={() => setBookingSlot(null)} className="btn btn-secondary">
                İptal
              </button>
              <button onClick={confirmBooking} className="btn btn-primary">
                <Check size={18} strokeWidth={2} />
                Onayla ve Randevu Al
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default UserBookAppointment;
