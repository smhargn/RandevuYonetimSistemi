import React, { useState, useEffect } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Mail, Lock, ArrowLeft, LogIn } from 'lucide-react';
import { useAuth } from '../contexts/AuthContext';
import './BusinessLogin.css';

const BusinessLogin = () => {
  const [formData, setFormData] = useState({
    email: '',
    password: '',
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const { businessLogin, isBusiness, loading: authLoading } = useAuth();
  const navigate = useNavigate();

  // Eğer zaten business olarak giriş yapıldıysa dashboard'a yönlendir
  useEffect(() => {
    if (!authLoading && isBusiness) {
      navigate('/business/dashboard', { replace: true });
    }
  }, [authLoading, isBusiness, navigate]);

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    const result = await businessLogin(formData.email, formData.password);

    if (result.success) {
      navigate('/business/dashboard');
    } else {
      setError(result.error);
    }

    setLoading(false);
  };

  return (
    <div className="business-login-page">
      <div className="login-container">
        <Link to="/" className="back-link">
          <ArrowLeft size={18} strokeWidth={2} />
          Ana Sayfaya Dön
        </Link>

        <div className="login-card">
          <div className="login-header">
            <div className="login-icon">
              <LogIn size={28} strokeWidth={2} />
            </div>
            <h1>İş Yeri Girişi</h1>
            <p>Randevularınızı yönetmek için giriş yapın</p>
          </div>

          {error && <div className="error-message">{error}</div>}

          <form onSubmit={handleSubmit} className="login-form">
            <div className="form-group">
              <label htmlFor="email">
                <Mail size={16} strokeWidth={2} />
                E-posta Adresi
              </label>
              <input
                type="email"
                id="email"
                name="email"
                value={formData.email}
                onChange={handleChange}
                required
                placeholder="ornek@sirket.com"
                className="form-input"
              />
            </div>

            <div className="form-group">
              <label htmlFor="password">
                <Lock size={16} strokeWidth={2} />
                Şifre
              </label>
              <input
                type="password"
                id="password"
                name="password"
                value={formData.password}
                onChange={handleChange}
                required
                placeholder="••••••••"
                className="form-input"
              />
            </div>

            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? (
                <>
                  <span className="spinner-small"></span>
                  Giriş yapılıyor...
                </>
              ) : (
                <>
                  <LogIn size={16} strokeWidth={2} />
                  Giriş Yap
                </>
              )}
            </button>
          </form>

          <div className="login-footer">
            <p>Hesabınız yok mu?</p>
            <Link to="/business/register">Kayıt Ol</Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default BusinessLogin;
