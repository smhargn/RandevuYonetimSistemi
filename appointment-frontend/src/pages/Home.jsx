import React from 'react';
import { Link } from 'react-router-dom';
import { Building2, User, ArrowRight, Calendar, Clock, Shield, CheckCircle2 } from 'lucide-react';
import './Home.css';

const Home = () => {
  const features = [
    { icon: Calendar, title: 'Kolay Randevu', description: 'Saniyeler içinde randevu alın' },
    { icon: Clock, title: 'Zaman Tasarrufu', description: 'Sıra beklemeden randevu oluşturun' },
    { icon: Shield, title: 'Güvenli', description: 'Verileriniz güvende' },
  ];

  return (
    <div className="home-page">
      {/* Hero Section */}
      <div className="hero-section">
        <div className="hero-content">
          <div className="hero-badge">
            <Calendar size={16} strokeWidth={2} />
            Randevu Sistemi
          </div>
          <h1 className="hero-title">
            İş Yerleri ve Müşteriler İçin
            <span>Kolay Randevu Yönetimi</span>
          </h1>
          <p className="hero-subtitle">
            Hızlı, güvenli ve kullanıcı dostu randevu yönetim platformu
          </p>
        </div>
      </div>

      {/* Login Cards */}
      <div className="login-section">
        <div className="login-cards">
          {/* Business Card */}
          <div className="login-card business-card">
            <div className="card-icon">
              <Building2 size={32} strokeWidth={2} />
            </div>
            <h2>İş Yeri Girişi</h2>
            <p>Randevularınızı yönetmek ve müşterilerinizle kolayca iletişim kurmak için iş yeri hesabınızla giriş yapın</p>
            <div className="card-actions">
              <Link to="/business/login" className="btn btn-primary">
                Giriş Yap
                <ArrowRight size={18} strokeWidth={2} />
              </Link>
              <Link to="/business/register" className="btn btn-secondary">
                Kayıt Ol
              </Link>
            </div>
          </div>

          {/* User Card */}
          <div className="login-card user-card">
            <div className="card-icon">
              <User size={32} strokeWidth={2} />
            </div>
            <h2>Müşteri Girişi</h2>
            <p>Favori iş yerlerinizden kolayca randevu almak ve takip etmek için müşteri hesabınızla giriş yapın</p>
            <div className="card-actions">
              <Link to="/user/login" className="btn btn-primary">
                Giriş Yap
                <ArrowRight size={18} strokeWidth={2} />
              </Link>
            </div>
          </div>
        </div>
      </div>

      {/* Features Section */}
      <div className="features-section">
        <div className="section-header">
          <h2>Özellikler</h2>
          <p>Platformumuz size neler sunar?</p>
        </div>
        <div className="features-grid">
          {features.map((feature, index) => (
            <div key={index} className="feature-card">
              <div className="feature-icon">
                <feature.icon size={24} strokeWidth={2} />
              </div>
              <h3>
                {feature.title}
                <CheckCircle2 size={16} strokeWidth={2} className="feature-check" />
              </h3>
              <p>{feature.description}</p>
            </div>
          ))}
        </div>
      </div>

      {/* Footer */}
      <div className="home-footer">
        <p>&copy; 2026 Randevu Sistemi. Tüm hakları saklıdır.</p>
      </div>
    </div>
  );
};

export default Home;
