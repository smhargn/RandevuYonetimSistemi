import { useState, useEffect } from 'react';
import { branchApi } from '../../api/api';
import ConfirmModal from '../../components/common/ConfirmModal';
import './BusinessBranches.css';

const BusinessBranches = () => {
  const [branches, setBranches] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [deleteModal, setDeleteModal] = useState({ show: false, id: null, name: '' });
  const [message, setMessage] = useState({ type: '', text: '' });

  const [formData, setFormData] = useState({
    id: null,
    name: '',
    address: '',
    phone: '',
    email: '',
    city: '',
    country: '',
    latitude: '',
    longitude: '',
  });

  useEffect(() => {
    loadBranches();
  }, []);

  const loadBranches = async () => {
    try {
      const response = await branchApi.getBranches();
      setBranches(response.data);
    } catch (error) {
      setMessage({ type: 'error', text: 'Şubeler yüklenemedi' });
    } finally {
      setLoading(false);
    }
  };

  const openModal = (branch = null) => {
    if (branch) {
      setFormData({
        id: branch.id,
        name: branch.name,
        address: branch.address || '',
        phone: branch.phone || '',
        email: branch.email || '',
        city: branch.city || '',
        country: branch.country || '',
        latitude: branch.latitude || '',
        longitude: branch.longitude || '',
      });
    } else {
      setFormData({
        id: null,
        name: '',
        address: '',
        phone: '',
        email: '',
        city: '',
        country: '',
        latitude: '',
        longitude: '',
      });
    }
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setFormData({
      id: null,
      name: '',
      address: '',
      phone: '',
      email: '',
      city: '',
      country: '',
      latitude: '',
      longitude: '',
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const data = {
        ...formData,
        latitude: formData.latitude ? parseFloat(formData.latitude) : null,
        longitude: formData.longitude ? parseFloat(formData.longitude) : null,
      };

      if (formData.id) {
        await branchApi.updateBranch(formData.id, data);
      } else {
        await branchApi.createBranch(data);
      }
      await loadBranches();
      closeModal();
      setMessage({ type: 'success', text: 'Şube başarıyla kaydedildi' });
    } catch (error) {
      setMessage({ type: 'error', text: error.response?.data?.message || 'Kayıt başarısız' });
    }
  };

  const confirmDelete = (branch) => {
    setDeleteModal({ show: true, id: branch.id, name: branch.name });
  };

  const handleDelete = async () => {
    try {
      await branchApi.deleteBranch(deleteModal.id);
      await loadBranches();
      setMessage({ type: 'success', text: 'Şube başarıyla silindi' });
    } catch (error) {
      setMessage({ type: 'error', text: 'Silme başarısız' });
    } finally {
      setDeleteModal({ show: false, id: null, name: '' });
    }
  };

  const setAsMain = async (branchId) => {
    try {
      await branchApi.setMainBranch(branchId);
      await loadBranches();
      setMessage({ type: 'success', text: 'Ana şube güncellendi' });
    } catch (error) {
      setMessage({ type: 'error', text: 'İşlem başarısız' });
    }
  };

  if (loading) {
    return <div className="loading">Yükleniyor...</div>;
  }

  return (
    <div className="business-branches">
      <div className="branches-header">
        <div>
          <h1>Şube Yönetimi</h1>
          <p>İşletmenizin şubelerini yönetin</p>
        </div>
        <button className="btn btn-primary" onClick={() => openModal()}>
          + Yeni Şube
        </button>
      </div>

      {message.text && (
        <div className={`alert alert-${message.type}`}>
          {message.text}
        </div>
      )}

      {branches.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon">🏢</div>
          <p>Henüz şube eklenmemiş</p>
          <button className="btn btn-primary" onClick={() => openModal()}>
            İlk Şubeyi Ekle
          </button>
        </div>
      ) : (
        <div className="branches-list">
          {branches.map((branch) => (
            <div key={branch.id} className="branch-card">
              {branch.isMain && (
                <div className="branch-badge-main">
                  ⭐ Ana Şube
                </div>
              )}
              <div className="branch-header">
                <div className="branch-icon">🏢</div>
                <h3>{branch.name}</h3>
              </div>
              <div className="branch-info">
                {branch.address && (
                  <div className="branch-info-item">
                    <span className="branch-info-icon">📍</span>
                    <span>{branch.address}</span>
                  </div>
                )}
                {branch.city && branch.country && (
                  <div className="branch-info-item">
                    <span className="branch-info-icon">🌍</span>
                    <span>{branch.city}, {branch.country}</span>
                  </div>
                )}
                {branch.phone && (
                  <div className="branch-info-item">
                    <span className="branch-info-icon">📞</span>
                    <span>{branch.phone}</span>
                  </div>
                )}
                {branch.email && (
                  <div className="branch-info-item">
                    <span className="branch-info-icon">✉️</span>
                    <span>{branch.email}</span>
                  </div>
                )}
                {(branch.latitude || branch.longitude) && (
                  <div className="branch-info-item">
                    <span className="branch-info-icon">📍</span>
                    <span>
                      {branch.latitude && `${branch.latitude}° N`}
                      {branch.latitude && branch.longitude && ', '}
                      {branch.longitude && `${branch.longitude}° E`}
                    </span>
                  </div>
                )}
              </div>
              <div className="branch-footer">
                {!branch.isMain && (
                  <button
                    onClick={() => setAsMain(branch.id)}
                    className="btn btn-text"
                  >
                    ⭐ Ana Şube Yap
                  </button>
                )}
                <div className="branch-actions">
                  <button
                    onClick={() => openModal(branch)}
                    className="btn-icon"
                    title="Düzenle"
                  >
                    ✏️
                  </button>
                  <button
                    onClick={() => confirmDelete(branch)}
                    className="btn-icon btn-icon-danger"
                    title="Sil"
                  >
                    🗑️
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Branch Form Modal */}
      {showModal && (
        <div className="modal-overlay" onClick={closeModal}>
          <div className="modal-container" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{formData.id ? 'Şube Düzenle' : 'Yeni Şube'}</h3>
              <button className="modal-close" onClick={closeModal}>×</button>
            </div>
            <form onSubmit={handleSubmit} className="modal-body">
              <div className="form-group">
                <label>Şube Adı *</label>
                <input
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  required
                  className="form-input"
                  placeholder="Örn: Merkez Şube"
                />
              </div>

              <div className="form-group">
                <label>Adres</label>
                <textarea
                  value={formData.address}
                  onChange={(e) => setFormData({ ...formData, address: e.target.value })}
                  className="form-textarea"
                  rows="2"
                  placeholder="Tam adres"
                />
              </div>

              <div className="form-row">
                <div className="form-group">
                  <label>Şehir</label>
                  <input
                    type="text"
                    value={formData.city}
                    onChange={(e) => setFormData({ ...formData, city: e.target.value })}
                    className="form-input"
                    placeholder="İstanbul"
                  />
                </div>

                <div className="form-group">
                  <label>Ülke</label>
                  <input
                    type="text"
                    value={formData.country}
                    onChange={(e) => setFormData({ ...formData, country: e.target.value })}
                    className="form-input"
                    placeholder="Türkiye"
                  />
                </div>
              </div>

              <div className="form-row">
                <div className="form-group">
                  <label>Telefon</label>
                  <input
                    type="tel"
                    value={formData.phone}
                    onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                    className="form-input"
                    placeholder="0555 123 4567"
                  />
                </div>

                <div className="form-group">
                  <label>E-posta</label>
                  <input
                    type="email"
                    value={formData.email}
                    onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                    className="form-input"
                    placeholder="sube@example.com"
                  />
                </div>
              </div>

              <div className="form-row">
                <div className="form-group">
                  <label>Enlem (Latitude)</label>
                  <input
                    type="number"
                    step="any"
                    value={formData.latitude}
                    onChange={(e) => setFormData({ ...formData, latitude: e.target.value })}
                    className="form-input"
                    placeholder="41.0082"
                  />
                </div>

                <div className="form-group">
                  <label>Boylam (Longitude)</label>
                  <input
                    type="number"
                    step="any"
                    value={formData.longitude}
                    onChange={(e) => setFormData({ ...formData, longitude: e.target.value })}
                    className="form-input"
                    placeholder="28.9784"
                  />
                </div>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={closeModal}>
                  İptal
                </button>
                <button type="submit" className="btn btn-primary">
                  {formData.id ? 'Güncelle' : 'Oluştur'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Confirmation Modal */}
      <ConfirmModal
        isOpen={deleteModal.show}
        title="Şube Sil"
        message={`"${deleteModal.name}" şubesini silmek istediğinizden emin misiniz?`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteModal({ show: false, id: null, name: '' })}
        confirmText="Evet, Sil"
        type="danger"
      />
    </div>
  );
};

export default BusinessBranches;
