import { useState, useEffect } from 'react';
import { User as UserIcon, Mail, Phone, Calendar, Building2, Hash, Save, Info } from 'lucide-react';
import { useAuth } from '../../contexts/AuthContext';
import './UserProfile.css';

const UserProfile = () => {
  const { user, updateUserProfile } = useAuth();
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState({ type: '', text: '' });

  const [formData, setFormData] = useState({
    name: '',
    email: '',
    phoneNumber: '',
    birthday: '',
    preferredContactMethod: 'PHONE',
  });

  useEffect(() => {
    if (user) {
      setFormData({
        name: user.name || '',
        email: user.email || '',
        phoneNumber: user.phoneNumber || user.phone || '',
        birthday: user.birthday || '',
        preferredContactMethod: user.preferredContactMethod || 'PHONE',
      });
    }
  }, [user]);

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setMessage({ type: '', text: '' });

    const result = await updateUserProfile({
      name: formData.name,
      email: formData.email,
      birthday: formData.birthday || null,
      preferredContactMethod: formData.preferredContactMethod,
    });

    if (result.success) {
      setMessage({ type: 'success', text: 'Profil başarıyla güncellendi!' });
    } else {
      setMessage({
        type: 'error',
        text: result.error || 'Güncelleme başarısız'
      });
    }

    setLoading(false);
  };

  return (
    <div className="user-profile fade-in">
      {/* Header */}
      <div className="profile-header">
        <div className="header-icon">
          <UserIcon size={28} strokeWidth={2} />
        </div>
        <div className="header-text">
          <h1>Profilim</h1>
          <p>Kişisel bilgilerinizi yönetin</p>
        </div>
      </div>

      {message.text && (
        <div className={`alert alert-${message.type}`}>
          {message.type === 'success' ? '✓' : '⚠'} {message.text}
        </div>
      )}

      <div className="profile-content">
        {/* Profile Card */}
        <div className="profile-card">
          <div className="profile-avatar">
            <UserIcon size={32} strokeWidth={2} />
          </div>
          <div className="profile-info">
            <h2>{user?.name || 'İsimsiz'}</h2>
            <p className="profile-id">ID: {user?.id || '-'}</p>
          </div>
        </div>

        {/* Edit Profile Form */}
        <div className="profile-form-card">
          <div className="card-title">
            <UserIcon size={20} strokeWidth={2} />
            <h3>Profili Düzenle</h3>
          </div>
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label htmlFor="name">
                <UserIcon size={16} strokeWidth={2} />
                Ad Soyad
              </label>
              <input
                type="text"
                id="name"
                name="name"
                value={formData.name}
                onChange={handleChange}
                className="form-input"
                placeholder="Adınız Soyadınız"
              />
            </div>

            <div className="form-group">
              <label htmlFor="phoneNumber">
                <Phone size={16} strokeWidth={2} />
                Telefon Numarası
              </label>
              <input
                type="tel"
                id="phoneNumber"
                name="phoneNumber"
                value={formData.phoneNumber || user?.phoneNumber || user?.phone || ''}
                disabled
                className="form-input disabled"
                placeholder="0555 123 4567"
              />
              <small className="form-hint">
                <Info size={12} strokeWidth={2} />
                Telefon numarası değiştirilemez
              </small>
            </div>

            <div className="form-group">
              <label htmlFor="email">
                <Mail size={16} strokeWidth={2} />
                E-posta
              </label>
              <input
                type="email"
                id="email"
                name="email"
                value={formData.email}
                onChange={handleChange}
                className="form-input"
                placeholder="ornek@email.com"
              />
            </div>

            <div className="form-group">
              <label htmlFor="birthday">
                <Calendar size={16} strokeWidth={2} />
                Doğum Tarihi
              </label>
              <input
                type="date"
                id="birthday"
                name="birthday"
                value={formData.birthday}
                onChange={handleChange}
                className="form-input"
              />
            </div>

            <div className="form-group">
              <label htmlFor="preferredContactMethod">
                <Phone size={16} strokeWidth={2} />
                İletişim Tercihi
              </label>
              <select
                id="preferredContactMethod"
                name="preferredContactMethod"
                value={formData.preferredContactMethod}
                onChange={handleChange}
                className="form-input"
              >
                <option value="PHONE">Telefon</option>
                <option value="SMS">SMS</option>
                <option value="EMAIL">E-posta</option>
              </select>
            </div>

            <div className="form-actions">
              <button type="submit" className="btn btn-primary" disabled={loading}>
                <Save size={18} strokeWidth={2} />
                {loading ? 'Kaydediliyor...' : 'Değişiklikleri Kaydet'}
              </button>
            </div>
          </form>
        </div>

        {/* Account Info */}
        <div className="info-card">
          <div className="card-title">
            <Hash size={20} strokeWidth={2} />
            <h3>Hesap Bilgileri</h3>
          </div>
          <div className="info-list">
            <div className="info-item">
              <span className="info-label">Telefon Numarası</span>
              <span className="info-value">{user?.phoneNumber || user?.phone || '-'}</span>
            </div>
            <div className="info-item">
              <span className="info-label">E-posta</span>
              <span className="info-value">{user?.email || '-'}</span>
            </div>
            <div className="info-item">
              <span className="info-label">Kayıt Tarihi</span>
              <span className="info-value">
                {user?.createdAt ? new Date(user.createdAt).toLocaleDateString('tr-TR') : '-'}
              </span>
            </div>
            {user?.businessName && (
              <div className="info-item">
                <span className="info-label">Bağlı İşletme</span>
                <span className="info-value">{user.businessName}</span>
              </div>
            )}
            {user?.businessCode && (
              <div className="info-item">
                <span className="info-label">İşletme Kodu</span>
                <span className="info-value">{user.businessCode}</span>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default UserProfile;
