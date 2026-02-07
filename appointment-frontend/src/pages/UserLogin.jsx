import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Phone, MapPin, ArrowLeft, LogIn } from 'lucide-react';
import { useAuth } from '../contexts/AuthContext';
import './UserLogin.css';

const UserLogin = () => {
  const [formData, setFormData] = useState({
    phoneNumber: '',
    businessCode: '',
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const { userLogin, isUser, loading: authLoading } = useAuth();
  const navigate = useNavigate();

  // Eğer zaten user olarak giriş yapıldıysa dashboard'a yönlendir
  useEffect(() => {
    if (!authLoading && isUser) {
      navigate('/user/dashboard', { replace: true });
    }
  }, [authLoading, isUser, navigate]);

  const handleChange = (e) => {
    let value = e.target.value;

    // Telefon numarası sadece rakam kabul etsin, 0 ile başlasın
    if (e.target.name === 'phoneNumber') {
      // Sadece rakamları al
      value = value.replace(/\D/g, '');
      // Boşsa veya 0 ile başlıyorsa kabul et, değilse 0 ekle
      if (value === '' || value.startsWith('0')) {
        // Maksimum 11 hane (05xxxxxxxxx)
        value = value.slice(0, 11);
      } else if (value.length > 0) {
        // 0 ile başlamıyorsa başına 0 ekle
        value = '0' + value.slice(0, 10);
      }
    }

    // Business kodu büyük harf
    if (e.target.name === 'businessCode') {
      value = value.toUpperCase();
    }

    setFormData({
      ...formData,
      [e.target.name]: value,
    });
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (!formData.phoneNumber || !formData.businessCode) {
      setError('Telefon numarası ve işletme kodu giriniz');
      return;
    }

    // Telefon numarası validation: 0 ile başlamalı ve 10-11 hane olmalı
    const phoneRegex = /^0\d{9,10}$/;
    if (!phoneRegex.test(formData.phoneNumber)) {
      setError('Telefon numarası 0 ile başlamalı ve 10-11 haneli olmalıdır');
      return;
    }

    setLoading(true);

    const result = await userLogin(formData);

    if (result.success) {
      navigate('/user/dashboard');
    } else {
      setError(result.error);
    }

    setLoading(false);
  };

  return (
    <div className="user-login-page">
      <div className="login-container">
        <Link to="/" className="back-link">
          <ArrowLeft size={18} strokeWidth={2} />
          Ana Sayfaya Dön
        </Link>

        <div className="login-card">
          <div className="login-header">
            <div className="login-icon">
              <LogIn size={32} strokeWidth={2} />
            </div>
            <h1>Müşteri Girişi</h1>
            <p>Randevu almak için giriş yapın</p>
          </div>

          {error && <div className="error-message">{error}</div>}

          <form onSubmit={handleSubmit} className="login-form">
            <div className="form-group">
              <label htmlFor="phoneNumber">
                <Phone size={18} strokeWidth={2} />
                Telefon Numaranız
              </label>
              <input
                type="tel"
                id="phoneNumber"
                name="phoneNumber"
                value={formData.phoneNumber}
                onChange={handleChange}
                placeholder="05301234567"
                maxLength={11}
                required
                className="form-input"
              />
            </div>

            <div className="form-group">
              <label htmlFor="businessCode">
                <MapPin size={18} strokeWidth={2} />
                İşletme Kodu
              </label>
              <input
                type="text"
                id="businessCode"
                name="businessCode"
                value={formData.businessCode}
                onChange={handleChange}
                placeholder="ISLETMEKODU"
                required
                className="form-input"
              />
              <span className="form-hint">İşletmenizin size verdiği kodu girin</span>
            </div>

            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? (
                <>
                  <span className="spinner-small"></span>
                  Giriş yapılıyor...
                </>
              ) : (
                <>
                  <LogIn size={18} strokeWidth={2} />
                  Giriş Yap
                </>
              )}
            </button>
          </form>

          <div className="login-footer">
            <p>İşletme sahibi misiniz?</p>
            <Link to="/business/login">İşletme Girişi Yapın</Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default UserLogin;
