import { useState, useEffect } from 'react';
import { serviceApi } from '../../api/api';
import ConfirmModal from '../../components/common/ConfirmModal';
import StatusBadge from '../../components/common/StatusBadge';
import './BusinessServices.css';

const BusinessServices = () => {
  const [services, setServices] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [activeTab, setActiveTab] = useState('services'); // 'services' or 'categories'

  // Service form state
  const [showServiceModal, setShowServiceModal] = useState(false);
  const [serviceForm, setServiceForm] = useState({
    id: null,
    name: '',
    description: '',
    duration: 30,
    price: 0,
    categoryId: '',
    active: true,
  });

  // Category form state
  const [showCategoryModal, setShowCategoryModal] = useState(false);
  const [categoryForm, setCategoryForm] = useState({
    id: null,
    name: '',
    description: '',
    color: '#667eea',
  });

  // Delete confirmation
  const [deleteModal, setDeleteModal] = useState({ show: false, type: '', id: null, name: '' });
  const [message, setMessage] = useState({ type: '', text: '' });

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [servicesRes, categoriesRes] = await Promise.all([
        serviceApi.getServices(),
        serviceApi.getCategories(),
      ]);
      setServices(servicesRes.data);
      setCategories(categoriesRes.data);
    } catch (error) {
      setMessage({ type: 'error', text: 'Veriler yüklenemedi' });
    } finally {
      setLoading(false);
    }
  };

  // Service handlers
  const openServiceModal = (service = null) => {
    if (service) {
      setServiceForm({
        id: service.id,
        name: service.name,
        description: service.description || '',
        duration: service.duration,
        price: service.price,
        categoryId: service.categoryId || '',
        active: service.active !== false,
      });
    } else {
      setServiceForm({
        id: null,
        name: '',
        description: '',
        duration: 30,
        price: 0,
        categoryId: '',
        active: true,
      });
    }
    setShowServiceModal(true);
  };

  const closeServiceModal = () => {
    setShowServiceModal(false);
    setServiceForm({
      id: null,
      name: '',
      description: '',
      duration: 30,
      price: 0,
      categoryId: '',
      active: true,
    });
  };

  const saveService = async (e) => {
    e.preventDefault();
    try {
      if (serviceForm.id) {
        await serviceApi.updateService(serviceForm.id, serviceForm);
      } else {
        await serviceApi.createService(serviceForm);
      }
      await loadData();
      closeServiceModal();
      setMessage({ type: 'success', text: 'Hizmet başarıyla kaydedildi' });
    } catch (error) {
      setMessage({ type: 'error', text: error.response?.data?.message || 'Kayıt başarısız' });
    }
  };

  const confirmDeleteService = (service) => {
    setDeleteModal({ show: true, type: 'service', id: service.id, name: service.name });
  };

  // Category handlers
  const openCategoryModal = (category = null) => {
    if (category) {
      setCategoryForm({
        id: category.id,
        name: category.name,
        description: category.description || '',
        color: category.color || '#667eea',
      });
    } else {
      setCategoryForm({
        id: null,
        name: '',
        description: '',
        color: '#667eea',
      });
    }
    setShowCategoryModal(true);
  };

  const closeCategoryModal = () => {
    setShowCategoryModal(false);
    setCategoryForm({
      id: null,
      name: '',
      description: '',
      color: '#667eea',
    });
  };

  const saveCategory = async (e) => {
    e.preventDefault();
    try {
      if (categoryForm.id) {
        await serviceApi.updateCategory(categoryForm.id, categoryForm);
      } else {
        await serviceApi.createCategory(categoryForm);
      }
      await loadData();
      closeCategoryModal();
      setMessage({ type: 'success', text: 'Kategori başarıyla kaydedildi' });
    } catch (error) {
      setMessage({ type: 'error', text: error.response?.data?.message || 'Kayıt başarısız' });
    }
  };

  const confirmDeleteCategory = (category) => {
    setDeleteModal({ show: true, type: 'category', id: category.id, name: category.name });
  };

  const handleDelete = async () => {
    try {
      if (deleteModal.type === 'service') {
        await serviceApi.deleteService(deleteModal.id);
      } else {
        await serviceApi.deleteCategory(deleteModal.id);
      }
      await loadData();
      setMessage({ type: 'success', text: 'Başarıyla silindi' });
    } catch (error) {
      setMessage({ type: 'error', text: 'Silme başarısız' });
    } finally {
      setDeleteModal({ show: false, type: '', id: null, name: '' });
    }
  };

  const getCategoryName = (categoryId) => {
    const cat = categories.find(c => c.id === categoryId);
    return cat ? cat.name : 'Kategorisiz';
  };

  const getCategoryColor = (categoryId) => {
    const cat = categories.find(c => c.id === categoryId);
    return cat ? cat.color : '#64748b';
  };

  if (loading) {
    return <div className="loading">Yükleniyor...</div>;
  }

  return (
    <div className="business-services">
      <div className="services-header">
        <h1>Hizmet Yönetimi</h1>
        <button className="btn btn-primary" onClick={() => openServiceModal()}>
          + Yeni Hizmet
        </button>
      </div>

      {message.text && (
        <div className={`alert alert-${message.type}`}>
          {message.text}
        </div>
      )}

      <div className="services-tabs">
        <button
          className={`tab ${activeTab === 'services' ? 'active' : ''}`}
          onClick={() => setActiveTab('services')}
        >
          Hizmetler
        </button>
        <button
          className={`tab ${activeTab === 'categories' ? 'active' : ''}`}
          onClick={() => setActiveTab('categories')}
        >
          Kategoriler
        </button>
      </div>

      {activeTab === 'services' && (
        <div className="services-content">
          {services.length === 0 ? (
            <div className="empty-state">
              <p>Henüz hizmet eklenmemiş</p>
              <button className="btn btn-primary" onClick={() => openServiceModal()}>
                İlk Hizmeti Ekle
              </button>
            </div>
          ) : (
            <div className="services-grid">
              {services.map((service) => (
                <div key={service.id} className="service-card">
                  <div
                    className="service-color-bar"
                    style={{ backgroundColor: getCategoryColor(service.categoryId) }}
                  />
                  <div className="service-card-header">
                    <h3>{service.name}</h3>
                    <div className="service-actions">
                      <button onClick={() => openServiceModal(service)} className="icon-btn">
                        ✏️
                      </button>
                      <button onClick={() => confirmDeleteService(service)} className="icon-btn">
                        🗑️
                      </button>
                    </div>
                  </div>
                  {service.description && (
                    <p className="service-description">{service.description}</p>
                  )}
                  <div className="service-details">
                    <span className="service-detail">
                      ⏱️ {service.duration} dakika
                    </span>
                    <span className="service-detail">
                      💰 ₺{service.price}
                    </span>
                  </div>
                  <div className="service-footer">
                    <span className="service-category">
                      {getCategoryName(service.categoryId)}
                    </span>
                    <StatusBadge status={service.active !== false ? 'active' : 'inactive'} />
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {activeTab === 'categories' && (
        <div className="categories-content">
          <div className="categories-header">
            <h3>Kategoriler</h3>
            <button className="btn btn-secondary" onClick={() => openCategoryModal()}>
              + Yeni Kategori
            </button>
          </div>
          {categories.length === 0 ? (
            <div className="empty-state">
              <p>Henüz kategori eklenmemiş</p>
              <button className="btn btn-secondary" onClick={() => openCategoryModal()}>
                İlk Kategoriyi Ekle
              </button>
            </div>
          ) : (
            <div className="categories-list">
              {categories.map((category) => (
                <div key={category.id} className="category-card">
                  <div
                    className="category-color"
                    style={{ backgroundColor: category.color }}
                  />
                  <div className="category-info">
                    <h4>{category.name}</h4>
                    {category.description && (
                      <p>{category.description}</p>
                    )}
                  </div>
                  <div className="category-actions">
                    <button onClick={() => openCategoryModal(category)} className="icon-btn">
                      ✏️
                    </button>
                    <button onClick={() => confirmDeleteCategory(category)} className="icon-btn">
                      🗑️
                    </button>
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Service Modal */}
      {showServiceModal && (
        <div className="modal-overlay" onClick={closeServiceModal}>
          <div className="modal-container" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{serviceForm.id ? 'Hizmet Düzenle' : 'Yeni Hizmet'}</h3>
              <button className="modal-close" onClick={closeServiceModal}>×</button>
            </div>
            <form onSubmit={saveService} className="modal-body">
              <div className="form-group">
                <label>Hizmet Adı *</label>
                <input
                  type="text"
                  value={serviceForm.name}
                  onChange={(e) => setServiceForm({ ...serviceForm, name: e.target.value })}
                  required
                  className="form-input"
                />
              </div>

              <div className="form-row">
                <div className="form-group">
                  <label>Süre (dakika) *</label>
                  <input
                    type="number"
                    value={serviceForm.duration}
                    onChange={(e) => setServiceForm({ ...serviceForm, duration: parseInt(e.target.value) || 0 })}
                    required
                    min="5"
                    step="5"
                    className="form-input"
                  />
                </div>

                <div className="form-group">
                  <label>Fiyat (₺) *</label>
                  <input
                    type="number"
                    value={serviceForm.price}
                    onChange={(e) => setServiceForm({ ...serviceForm, price: parseFloat(e.target.value) || 0 })}
                    required
                    min="0"
                    step="0.01"
                    className="form-input"
                  />
                </div>
              </div>

              <div className="form-group">
                <label>Kategori</label>
                <select
                  value={serviceForm.categoryId}
                  onChange={(e) => setServiceForm({ ...serviceForm, categoryId: e.target.value })}
                  className="form-input"
                >
                  <option value="">Kategori Seçin</option>
                  {categories.map((cat) => (
                    <option key={cat.id} value={cat.id}>{cat.name}</option>
                  ))}
                </select>
              </div>

              <div className="form-group">
                <label>Açıklama</label>
                <textarea
                  value={serviceForm.description}
                  onChange={(e) => setServiceForm({ ...serviceForm, description: e.target.value })}
                  className="form-textarea"
                  rows="3"
                />
              </div>

              <div className="form-group checkbox-group">
                <label className="checkbox-label">
                  <input
                    type="checkbox"
                    checked={serviceForm.active}
                    onChange={(e) => setServiceForm({ ...serviceForm, active: e.target.checked })}
                  />
                  <span>Aktif</span>
                </label>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={closeServiceModal}>
                  İptal
                </button>
                <button type="submit" className="btn btn-primary">
                  {serviceForm.id ? 'Güncelle' : 'Oluştur'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Category Modal */}
      {showCategoryModal && (
        <div className="modal-overlay" onClick={closeCategoryModal}>
          <div className="modal-container" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{categoryForm.id ? 'Kategori Düzenle' : 'Yeni Kategori'}</h3>
              <button className="modal-close" onClick={closeCategoryModal}>×</button>
            </div>
            <form onSubmit={saveCategory} className="modal-body">
              <div className="form-group">
                <label>Kategori Adı *</label>
                <input
                  type="text"
                  value={categoryForm.name}
                  onChange={(e) => setCategoryForm({ ...categoryForm, name: e.target.value })}
                  required
                  className="form-input"
                />
              </div>

              <div className="form-group">
                <label>Renk</label>
                <div className="color-picker">
                  <input
                    type="color"
                    value={categoryForm.color}
                    onChange={(e) => setCategoryForm({ ...categoryForm, color: e.target.value })}
                    className="color-input"
                  />
                  <span>{categoryForm.color}</span>
                </div>
              </div>

              <div className="form-group">
                <label>Açıklama</label>
                <textarea
                  value={categoryForm.description}
                  onChange={(e) => setCategoryForm({ ...categoryForm, description: e.target.value })}
                  className="form-textarea"
                  rows="3"
                />
              </div>

              <div className="modal-footer">
                <button type="button" className="btn btn-secondary" onClick={closeCategoryModal}>
                  İptal
                </button>
                <button type="submit" className="btn btn-primary">
                  {categoryForm.id ? 'Güncelle' : 'Oluştur'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Delete Confirmation Modal */}
      <ConfirmModal
        isOpen={deleteModal.show}
        title={`${deleteModal.type === 'service' ? 'Hizmet' : 'Kategori'} Sil`}
        message={`"${deleteModal.name}" ${deleteModal.type === 'service' ? 'hizmetini' : 'kategorisini'} silmek istediğinizden emin misiniz?`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteModal({ show: false, type: '', id: null, name: '' })}
        confirmText="Evet, Sil"
        type="danger"
      />
    </div>
  );
};

export default BusinessServices;
