import { useState, useEffect } from 'react';
import { employeeApi, serviceApi } from '../../api/api';
import ConfirmModal from '../../components/common/ConfirmModal';
import StatusBadge from '../../components/common/StatusBadge';
import './BusinessEmployees.css';

const BusinessEmployees = () => {
  const [employees, setEmployees] = useState([]);
  const [services, setServices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [showServiceAssignModal, setShowServiceAssignModal] = useState(false);
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [deleteModal, setDeleteModal] = useState({ show: false, id: null, name: '' });
  const [message, setMessage] = useState({ type: '', text: '' });

  const [formData, setFormData] = useState({
    id: null,
    name: '',
    email: '',
    phone: '',
    bio: '',
    active: true,
  });

  const [assignedServices, setAssignedServices] = useState([]);

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [employeesRes, servicesRes] = await Promise.all([
        employeeApi.getEmployees(),
        serviceApi.getServices(),
      ]);
      setEmployees(employeesRes.data);
      setServices(servicesRes.data);
    } catch (error) {
      setMessage({ type: 'error', text: 'Veriler yüklenemedi' });
    } finally {
      setLoading(false);
    }
  };

  const openModal = (employee = null) => {
    if (employee) {
      setFormData({
        id: employee.id,
        name: employee.name,
        email: employee.email || '',
        phone: employee.phone || '',
        bio: employee.bio || '',
        active: employee.active !== false,
      });
    } else {
      setFormData({
        id: null,
        name: '',
        email: '',
        phone: '',
        bio: '',
        active: true,
      });
    }
    setShowModal(true);
  };

  const closeModal = () => {
    setShowModal(false);
    setFormData({
      id: null,
      name: '',
      email: '',
      phone: '',
      bio: '',
      active: true,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (formData.id) {
        await employeeApi.updateEmployee(formData.id, formData);
      } else {
        await employeeApi.createEmployee(formData);
      }
      await loadData();
      closeModal();
      setMessage({ type: 'success', text: 'Çalışan başarıyla kaydedildi' });
    } catch (error) {
      setMessage({ type: 'error', text: error.response?.data?.message || 'Kayıt başarısız' });
    }
  };

  const confirmDelete = (employee) => {
    setDeleteModal({ show: true, id: employee.id, name: employee.name });
  };

  const handleDelete = async () => {
    try {
      await employeeApi.deleteEmployee(deleteModal.id);
      await loadData();
      setMessage({ type: 'success', text: 'Çalışan başarıyla silindi' });
    } catch (error) {
      setMessage({ type: 'error', text: 'Silme başarısız' });
    } finally {
      setDeleteModal({ show: false, id: null, name: '' });
    }
  };

  const openServiceAssignModal = async (employee) => {
    setSelectedEmployee(employee);
    setAssignedServices(employee.serviceIds || []);
    setShowServiceAssignModal(true);
  };

  const closeServiceAssignModal = () => {
    setShowServiceAssignModal(false);
    setSelectedEmployee(null);
    setAssignedServices([]);
  };

  const toggleService = (serviceId) => {
    if (assignedServices.includes(serviceId)) {
      setAssignedServices(assignedServices.filter(id => id !== serviceId));
    } else {
      setAssignedServices([...assignedServices, serviceId]);
    }
  };

  const saveServiceAssignments = async () => {
    try {
      await employeeApi.assignServices(selectedEmployee.id, assignedServices);
      await loadData();
      closeServiceAssignModal();
      setMessage({ type: 'success', text: 'Hizmet atamaları güncellendi' });
    } catch (error) {
      setMessage({ type: 'error', text: 'Güncelleme başarısız' });
    }
  };

  const getEmployeeServices = (employee) => {
    if (!employee.serviceIds) return [];
    return services.filter(s => employee.serviceIds.includes(s.id));
  };

  if (loading) {
    return <div className="loading">Yükleniyor...</div>;
  }

  return (
    <div className="business-employees">
      <div className="employees-header">
        <div>
          <h1>Çalışan Yönetimi</h1>
          <p>Çalışanlarınızı ve hizmet atamalarını yönetin</p>
        </div>
        <button className="btn btn-primary" onClick={() => openModal()}>
          + Yeni Çalışan
        </button>
      </div>

      {message.text && (
        <div className={`alert alert-${message.type}`}>
          {message.text}
        </div>
      )}

      {employees.length === 0 ? (
        <div className="empty-state">
          <p>Henüz çalışan eklenmemiş</p>
          <button className="btn btn-primary" onClick={() => openModal()}>
            İlk Çalışanı Ekle
          </button>
        </div>
      ) : (
        <div className="employees-grid">
          {employees.map((employee) => (
            <div key={employee.id} className="employee-card">
              <div className="employee-avatar">
                {employee.name.charAt(0).toUpperCase()}
              </div>
              <div className="employee-info">
                <h3>{employee.name}</h3>
                {employee.email && <p className="employee-email">📧 {employee.email}</p>}
                {employee.phone && <p className="employee-phone">📱 {employee.phone}</p>}
                {employee.bio && <p className="employee-bio">{employee.bio}</p>}
              </div>
              <div className="employee-services">
                <strong>Hizmetler:</strong>
                {getEmployeeServices(employee).length > 0 ? (
                  <div className="service-tags">
                    {getEmployeeServices(employee).map((service) => (
                      <span key={service.id} className="service-tag">
                        {service.name}
                      </span>
                    ))}
                  </div>
                ) : (
                  <span className="no-services">Atanmış hizmet yok</span>
                )}
              </div>
              <div className="employee-footer">
                <StatusBadge status={employee.active !== false ? 'active' : 'inactive'} />
                <div className="employee-actions">
                  <button
                    onClick={() => openServiceAssignModal(employee)}
                    className="btn-icon"
                    title="Hizmet Ata"
                  >
                    🛎️
                  </button>
                  <button
                    onClick={() => openModal(employee)}
                    className="btn-icon"
                    title="Düzenle"
                  >
                    ✏️
                  </button>
                  <button
                    onClick={() => confirmDelete(employee)}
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

      {/* Employee Form Modal */}
      {showModal && (
        <div className="modal-overlay" onClick={closeModal}>
          <div className="modal-container" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{formData.id ? 'Çalışan Düzenle' : 'Yeni Çalışan'}</h3>
              <button className="modal-close" onClick={closeModal}>×</button>
            </div>
            <form onSubmit={handleSubmit} className="modal-body">
              <div className="form-group">
                <label>Ad Soyad *</label>
                <input
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({ ...formData, name: e.target.value })}
                  required
                  className="form-input"
                />
              </div>

              <div className="form-group">
                <label>E-posta</label>
                <input
                  type="email"
                  value={formData.email}
                  onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                  className="form-input"
                />
              </div>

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
                <label>Biyografi</label>
                <textarea
                  value={formData.bio}
                  onChange={(e) => setFormData({ ...formData, bio: e.target.value })}
                  className="form-textarea"
                  rows="3"
                  placeholder="Çalışan hakkında kısa bilgi"
                />
              </div>

              <div className="form-group checkbox-group">
                <label className="checkbox-label">
                  <input
                    type="checkbox"
                    checked={formData.active}
                    onChange={(e) => setFormData({ ...formData, active: e.target.checked })}
                  />
                  <span>Aktif</span>
                </label>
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

      {/* Service Assignment Modal */}
      {showServiceAssignModal && selectedEmployee && (
        <div className="modal-overlay" onClick={closeServiceAssignModal}>
          <div className="modal-container" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>Hizmet Atama - {selectedEmployee.name}</h3>
              <button className="modal-close" onClick={closeServiceAssignModal}>×</button>
            </div>
            <div className="modal-body">
              {services.length === 0 ? (
                <p className="no-services-message">
                  Henüz hizmet eklenmemiş. Önce hizmet ekleyin.
                </p>
              ) : (
                <div className="service-list">
                  {services.map((service) => (
                    <label key={service.id} className="service-item">
                      <input
                        type="checkbox"
                        checked={assignedServices.includes(service.id)}
                        onChange={() => toggleService(service.id)}
                      />
                      <div className="service-item-info">
                        <span className="service-item-name">{service.name}</span>
                        <span className="service-item-details">
                          {service.duration} dk • ₺{service.price}
                        </span>
                      </div>
                    </label>
                  ))}
                </div>
              )}
            </div>
            <div className="modal-footer">
              <button type="button" className="btn btn-secondary" onClick={closeServiceAssignModal}>
                İptal
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={saveServiceAssignments}
                disabled={services.length === 0}
              >
                Kaydet
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Delete Confirmation Modal */}
      <ConfirmModal
        isOpen={deleteModal.show}
        title="Çalışan Sil"
        message={`"${deleteModal.name}" çalışanını silmek istediğinizden emin misiniz?`}
        onConfirm={handleDelete}
        onCancel={() => setDeleteModal({ show: false, id: null, name: '' })}
        confirmText="Evet, Sil"
        type="danger"
      />
    </div>
  );
};

export default BusinessEmployees;
