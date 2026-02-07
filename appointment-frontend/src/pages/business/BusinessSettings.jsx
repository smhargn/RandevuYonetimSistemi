import { useState, useEffect } from 'react';
import { businessApi } from '../../api/api';
import ConfirmModal from '../../components/common/ConfirmModal';
import StatusBadge from '../../components/common/StatusBadge';
import './BusinessSettings.css';

const BusinessSettings = () => {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [showDeleteModal, setShowDeleteModal] = useState(false);
  const [message, setMessage] = useState({ type: '', text: '' });

  const [formData, setFormData] = useState({
    name: '',
    email: '',
    phone: '',
    address: '',
    description: '',
  });

  useEffect(() => {
    loadProfile();
  }, []);

  const loadProfile = async () => {
    try {
      const response = await businessApi.getProfile();
      setProfile(response.data);
      setFormData({
        name: response.data.name || '',
        email: response.data.email || '',
        phone: response.data.phone || '',
        address: response.data.address || '',
        description: response.data.description || '',
      });
    } catch (error) {
      setMessage({ type: 'error', text: 'Profil yüklenemedi' });
    } finally {
      setLoading(false);
    }
  };

  const handleChange = (e) => {
    setFormData({ ...formData, [e.target.name]: e.target.value });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setMessage({ type: '', text: '' });

    try {
      await businessApi.updateProfile(formData);
      await loadProfile();
      setMessage({ type: 'success', text: 'Profil başarıyla güncellendi' });
    } catch (error) {
      setMessage({ type: 'error', text: error.response?.data?.message || 'Güncelleme başarısız' });
    } finally {
      setSaving(false);
    }
  };

  const handleDeleteAccount = async () => {
    try {
      await businessApi.deleteProfile();
      localStorage.clear();
      window.location.href = '/';
    } catch (error) {
      setMessage({ type: 'error', text: 'Hesap silinemedi' });
      setShowDeleteModal(false);
    }
  };

  if (loading) {
    return <div className="loading">Yükleniyor...</div>;
  }

  return (
    <div className="business-settings">
      <div className="settings-header">
        <h1>İşletme Ayarları</h1>
        <p>İşletme bilgilerinizi buradan yönetebilirsiniz</p>
      </div>

      {message.text && (
        <div className={`alert alert-${message.type}`}>
          {message.text}
        </div>
      )}

      <div className="settings-content">
        <div className="settings-card">
          <form onSubmit={handleSubmit} className="settings-form">
            <div className="form-group">
              <label>İşletme Kodu</label>
              <input
                type="text"
                value={profile?.businessCode || ''}
                disabled
                className="form-input readonly"
              />
              <small>Bu kod ile müşterileriniz size ulaşabilir</small>
            </div>

            <div className="form-row">
              <div className="form-group">
                <label htmlFor="name">İşletme Adı *</label>
                <input
                  type="text"
                  id="name"
                  name="name"
                  value={formData.name}
                  onChange={handleChange}
                  required
                  className="form-input"
                />
              </div>

              <div className="form-group">
                <label htmlFor="email">E-posta *</label>
                <input
                  type="email"
                  id="email"
                  name="email"
                  value={formData.email}
                  onChange={handleChange}
                  required
                  className="form-input"
                />
              </div>
            </div>

            <div className="form-group">
              <label htmlFor="phone">Telefon</label>
              <input
                type="tel"
                id="phone"
                name="phone"
                value={formData.phone}
                onChange={handleChange}
                className="form-input"
                placeholder="Örn: 0555 123 4567"
              />
            </div>

            <div className="form-group">
              <label htmlFor="address">Adres</label>
              <textarea
                id="address"
                name="address"
                value={formData.address}
                onChange={handleChange}
                className="form-textarea"
                rows="3"
                placeholder="İşletme adresiniz"
              />
            </div>

            <div className="form-group">
              <label htmlFor="description">Açıklama</label>
              <textarea
                id="description"
                name="description"
                value={formData.description}
                onChange={handleChange}
                className="form-textarea"
                rows="4"
                placeholder="İşletmeniz hakkında bilgi"
              />
            </div>

            <div className="form-actions">
              <button type="submit" className="btn btn-primary" disabled={saving}>
                {saving ? 'Kaydediliyor...' : 'Değişiklikleri Kaydet'}
              </button>
            </div>
          </form>
        </div>

        <div className="settings-card settings-card-danger">
          <h2>Tehlikeli Bölge</h2>
          <p>Hesabınızı silerek tüm verilerinizi kalıcı olarak silebilirsiniz. Bu işlem geri alınamaz.</p>
          <button
            className="btn btn-danger"
            onClick={() => setShowDeleteModal(true)}
          >
            Hesabı Sil
          </button>
        </div>
      </div>

      <ConfirmModal
        isOpen={showDeleteModal}
        title="Hesabı Sil"
        message="Bu işlemi onaylarsanız hesabınız ve tüm verileriniz kalıcı olarak silinecektir. Bu işlem geri alınamaz. Devam etmek istiyor musunuz?"
        onConfirm={handleDeleteAccount}
        onCancel={() => setShowDeleteModal(false)}
        confirmText="Evet, Sil"
        cancelText="İptal"
        type="danger"
      />
    </div>
  );
};

export default BusinessSettings;
