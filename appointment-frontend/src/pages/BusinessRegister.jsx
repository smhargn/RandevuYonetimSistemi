import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Building2, Mail, Phone, MapPin, FileText, Lock, ArrowLeft, UserPlus } from 'lucide-react';
import { useAuth } from '../contexts/AuthContext';
import './BusinessRegister.css';

const BusinessRegister = () => {
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    password: '',
    confirmPassword: '',
    phone: '',
    address: '',
    description: '',
  });
  const [errors, setErrors] = useState({});
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [showSuccessModal, setShowSuccessModal] = useState(false);
  const [businessCode, setBusinessCode] = useState('');

  const { businessRegister, isBusiness, loading: authLoading } = useAuth();
  const navigate = useNavigate();

  // Email regex
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  // Türk telefon numarası regex (05xxxxxxxxx)
  const phoneRegex = /^0\d{9,10}$/;

  const handleChange = (e) => {
    let value = e.target.value;

    // Telefon numarası formatlaması
    if (e.target.name === 'phone') {
      // Sadece rakamları al
      value = value.replace(/\D/g, '');
      // Boşsa veya 0 ile başlıyorsa kabul et
      if (value === '' || value.startsWith('0')) {
        value = value.slice(0, 11);
      } else if (value.length > 0) {
        // 0 ile başlamıyorsa başına 0 ekle
        value = '0' + value.slice(0, 10);
      }
    }

    setFormData({
      ...formData,
      [e.target.name]: value,
    });
    // Alan hatasını temizle
    if (errors[e.target.name]) {
      setErrors({ ...errors, [e.target.name]: '' });
    }
    setError('');
  };

  const validateForm = () => {
    const newErrors = {};

    // İş yeri adı validation
    if (!formData.name.trim()) {
      newErrors.name = 'İş yeri adı gereklidir';
    } else if (formData.name.trim().length < 3) {
      newErrors.name = 'İş yeri adı en az 3 karakter olmalıdır';
    }

    // Email validation
    if (!formData.email.trim()) {
      newErrors.email = 'E-posta adresi gereklidir';
    } else if (!emailRegex.test(formData.email)) {
      newErrors.email = 'Geçerli bir e-posta adresi giriniz';
    }

    // Telefon validation (opsiyonel ama girilirse doğru olmalı)
    if (formData.phone && !phoneRegex.test(formData.phone)) {
      newErrors.phone = 'Telefon numarası 0 ile başlamalı ve 10-11 haneli olmalıdır';
    }

    // Adres validation
    if (!formData.address.trim()) {
      newErrors.address = 'Adres bilgisi gereklidir';
    }

    // Şifre validation
    if (!formData.password) {
      newErrors.password = 'Şifre gereklidir';
    } else if (formData.password.length < 6) {
      newErrors.password = 'Şifre en az 6 karakter olmalıdır';
    } else if (!/(?=.*[a-zA-Z])(?=.*\d)/.test(formData.password)) {
      newErrors.password = 'Şifre en az bir harf ve bir rakam içermelidir';
    }

    // Şifre tekrar validation
    if (!formData.confirmPassword) {
      newErrors.confirmPassword = 'Şifre tekrarı gereklidir';
    } else if (formData.password !== formData.confirmPassword) {
      newErrors.confirmPassword = 'Şifreler eşleşmiyor';
    }

    setErrors(newErrors);
    return Object.keys(newErrors).length === 0;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    if (!validateForm()) {
      return;
    }

    setLoading(true);

    const { confirmPassword, ...registerData } = formData;
    const result = await businessRegister(registerData);

    if (result.success) {
      setBusinessCode(result.businessCode || 'Dashboard\'da görebilirsiniz');
      setShowSuccessModal(true);
    } else {
      setError(result.error);
    }

    setLoading(false);
  };

  const handleModalClose = () => {
    setShowSuccessModal(false);
    navigate('/business/dashboard');
  };

  return (
    <div className="business-register-page">
      <div className="register-container">
        <Link to="/" className="back-link">
          <ArrowLeft size={18} strokeWidth={2} />
          Ana Sayfaya Dön
        </Link>

        <div className="register-card">
          <div className="register-header">
            <div className="register-icon">
              <UserPlus size={26} strokeWidth={2} />
            </div>
            <h1>İş Yesti Kaydı</h1>
            <p>Randevu sistemi için yeni bir iş yeri hesabı oluşturun</p>
          </div>

          {error && <div className="error-message">{error}</div>}

          <form onSubmit={handleSubmit} className="register-form">
            <div className="form-group">
              <label htmlFor="name">
                <Building2 size={14} strokeWidth={2} />
                İş Yeri Adı *
              </label>
              <input
                type="text"
                id="name"
                name="name"
                value={formData.name}
                onChange={handleChange}
                placeholder="Şirket Adı"
                className={`form-input ${errors.name ? 'input-error' : ''}`}
              />
              {errors.name && <span className="field-error">{errors.name}</span>}
            </div>

            <div className="form-row">
              <div className="form-group">
                <label htmlFor="email">
                  <Mail size={14} strokeWidth={2} />
                  E-posta *
                </label>
                <input
                  type="email"
                  id="email"
                  name="email"
                  value={formData.email}
                  onChange={handleChange}
                  placeholder="ornek@sirket.com"
                  className={`form-input ${errors.email ? 'input-error' : ''}`}
                />
                {errors.email && <span className="field-error">{errors.email}</span>}
              </div>

              <div className="form-group">
                <label htmlFor="phone">
                  <Phone size={14} strokeWidth={2} />
                  Telefon
                </label>
                <input
                  type="tel"
                  id="phone"
                  name="phone"
                  value={formData.phone}
                  onChange={handleChange}
                  placeholder="05301234567"
                  maxLength={11}
                  className={`form-input ${errors.phone ? 'input-error' : ''}`}
                />
                {errors.phone && <span className="field-error">{errors.phone}</span>}
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="address">
                <MapPin size={14} strokeWidth={2} />
                Adres *
              </label>
              <input
                type="text"
                id="address"
                name="address"
                value={formData.address}
                onChange={handleChange}
                placeholder="Şehir, Mahalle, Sokak..."
                className={`form-input ${errors.address ? 'input-error' : ''}`}
              />
              {errors.address && <span className="field-error">{errors.address}</span>}
            </div>

            <div className="form-group">
              <label htmlFor="description">
                <FileText size={14} strokeWidth={2} />
                Açıklama
              </label>
              <textarea
                id="description"
                name="description"
                value={formData.description}
                onChange={handleChange}
                placeholder="İş yeriniz hakkında kısa bilgi..."
                rows="2"
                className="form-textarea"
              />
            </div>

            <div className="form-row">
              <div className="form-group">
                <label htmlFor="password">
                  <Lock size={14} strokeWidth={2} />
                  Şifre *
                </label>
                <input
                  type="password"
                  id="password"
                  name="password"
                  value={formData.password}
                  onChange={handleChange}
                  placeholder="Min. 6 karakter, harf ve rakam"
                  className={`form-input ${errors.password ? 'input-error' : ''}`}
                />
                {errors.password && <span className="field-error">{errors.password}</span>}
              </div>

              <div className="form-group">
                <label htmlFor="confirmPassword">
                  <Lock size={14} strokeWidth={2} />
                  Şifre Tekrar *
                </label>
                <input
                  type="password"
                  id="confirmPassword"
                  name="confirmPassword"
                  value={formData.confirmPassword}
                  onChange={handleChange}
                  placeholder="Şifre tekrar"
                  className={`form-input ${errors.confirmPassword ? 'input-error' : ''}`}
                />
                {errors.confirmPassword && <span className="field-error">{errors.confirmPassword}</span>}
              </div>
            </div>

            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? (
                <>
                  <span className="spinner-small"></span>
                  Kayıt yapılıyor...
                </>
              ) : (
                <>
                  <UserPlus size={16} strokeWidth={2} />
                  Kayıt Ol
                </>
              )}
            </button>
          </form>

          <div className="register-footer">
            <p>Zaten hesabınız var mı?</p>
            <Link to="/business/login">Giriş Yap</Link>
          </div>
        </div>
      </div>

      {/* Success Modal */}
      {showSuccessModal && (
        <div className="modal-overlay" onClick={handleModalClose}>
          <div className="success-modal" onClick={(e) => e.stopPropagation()}>
            <div className="success-icon">✓</div>
            <h2>Kayıt Başarılı!</h2>
            <p>İş Yeri Kodunuz:</p>
            <div className="business-code-display">{businessCode}</div>
            <p className="success-note">Bu kodu müşterilerinizle paylaşabilirsiniz.</p>
            <button className="btn btn-primary" onClick={handleModalClose}>
              Dashboard'a Git
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default BusinessRegister;
