import { useState, useEffect } from 'react';
import { customerApi } from '../../api/api';
import ConfirmModal from '../../components/common/ConfirmModal';
import './BusinessCustomers.css';

const BusinessCustomers = () => {
  const [customers, setCustomers] = useState([]);
  const [tags, setTags] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedCustomer, setSelectedCustomer] = useState(null);

  // Customer detail view
  const [showCustomerDetail, setShowCustomerDetail] = useState(false);
  const [customerDetail, setCustomerDetail] = useState(null);
  const [customerNotes, setCustomerNotes] = useState([]);
  const [customerTags, setCustomerTags] = useState([]);

  // Note modal
  const [showNoteModal, setShowNoteModal] = useState(false);
  const [noteForm, setNoteForm] = useState({ content: '' });
  const [editingNote, setEditingNote] = useState(null);

  // Tag modal
  const [showTagModal, setShowTagModal] = useState(false);
  const [tagForm, setTagForm] = useState({ id: null, name: '', color: '#667eea', description: '' });
  const [deleteModal, setDeleteModal] = useState({ show: false, type: '', id: null, name: '' });

  // Assign tag modal
  const [showAssignTagModal, setShowAssignTagModal] = useState(false);

  const [message, setMessage] = useState({ type: '', text: '' });
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);

  useEffect(() => {
    loadCustomers();
    loadTags();
  }, [page]);

  const loadCustomers = async () => {
    try {
      const response = await customerApi.getCustomers({ page, size: 20 });
      setCustomers(response.data.content || response.data);
      setTotalPages(response.data.totalPages || 1);
    } catch (error) {
      setMessage({ type: 'error', text: 'Müşteriler yüklenemedi' });
    } finally {
      setLoading(false);
    }
  };

  const loadTags = async () => {
    try {
      const response = await customerApi.getTags();
      setTags(response.data);
    } catch (error) {
      // Error loading tags
    }
  };

  const loadCustomerDetail = async (userId) => {
    try {
      const [detailRes, notesRes, tagsRes] = await Promise.all([
        customerApi.getCustomer(userId),
        customerApi.getCustomerNotes(userId),
        customerApi.getCustomerTags(userId),
      ]);
      setCustomerDetail(detailRes.data);
      setCustomerNotes(notesRes.data);
      setCustomerTags(tagsRes.data);
      setShowCustomerDetail(true);
    } catch (error) {
      setMessage({ type: 'error', text: 'Müşteri detayları yüklenemedi' });
    }
  };

  const openNoteModal = (note = null) => {
    if (note) {
      setEditingNote(note);
      setNoteForm({ content: note.content });
    } else {
      setEditingNote(null);
      setNoteForm({ content: '' });
    }
    setShowNoteModal(true);
  };

  const closeNoteModal = () => {
    setShowNoteModal(false);
    setNoteForm({ content: '' });
    setEditingNote(null);
  };

  const saveNote = async () => {
    try {
      if (editingNote) {
        await customerApi.updateCustomerNote(customerDetail.id, editingNote.id, noteForm);
      } else {
        await customerApi.createCustomerNote(customerDetail.id, noteForm);
      }
      await loadCustomerDetail(customerDetail.id);
      closeNoteModal();
      setMessage({ type: 'success', text: 'Not kaydedildi' });
    } catch (error) {
      setMessage({ type: 'error', text: 'İşlem başarısız' });
    }
  };

  const confirmDeleteNote = (note) => {
    setDeleteModal({ show: true, type: 'note', id: note.id, name: '' });
  };

  const openTagModal = (tag = null) => {
    if (tag) {
      setTagForm({ id: tag.id, name: tag.name, color: tag.color || '#667eea', description: tag.description || '' });
    } else {
      setTagForm({ id: null, name: '', color: '#667eea', description: '' });
    }
    setShowTagModal(true);
  };

  const closeTagModal = () => {
    setShowTagModal(false);
  };

  const saveTag = async () => {
    try {
      if (tagForm.id) {
        await customerApi.updateTag(tagForm.id, tagForm);
      } else {
        await customerApi.createTag(tagForm);
      }
      await loadTags();
      closeTagModal();
      setMessage({ type: 'success', text: 'Etiket kaydedildi' });
    } catch (error) {
      setMessage({ type: 'error', text: 'İşlem başarısız' });
    }
  };

  const confirmDeleteTag = (tag) => {
    setDeleteModal({ show: true, type: 'tag', id: tag.id, name: tag.name });
  };

  const openAssignTagModal = () => {
    setShowAssignTagModal(true);
  };

  const closeAssignTagModal = () => {
    setShowAssignTagModal(false);
  };

  const toggleTagAssignment = async (tagId) => {
    try {
      const isAssigned = customerTags.some(t => t.id === tagId);
      if (isAssigned) {
        await customerApi.removeTag(customerDetail.id, tagId);
      } else {
        await customerApi.assignTag(customerDetail.id, tagId);
      }
      await loadCustomerDetail(customerDetail.id);
    } catch (error) {
      setMessage({ type: 'error', text: 'İşlem başarısız' });
    }
  };

  const handleDelete = async () => {
    try {
      if (deleteModal.type === 'note') {
        await customerApi.deleteCustomerNote(customerDetail.id, deleteModal.id);
        await loadCustomerDetail(customerDetail.id);
      } else if (deleteModal.type === 'tag') {
        await customerApi.deleteTag(deleteModal.id);
        await loadTags();
      }
      setMessage({ type: 'success', text: 'Başarıyla silindi' });
    } catch (error) {
      setMessage({ type: 'error', text: 'Silme başarısız' });
    } finally {
      setDeleteModal({ show: false, type: '', id: null, name: '' });
    }
  };

  const filteredCustomers = customers.filter(c =>
    c.name?.toLowerCase().includes(searchTerm.toLowerCase()) ||
    c.phone?.includes(searchTerm) ||
    c.email?.toLowerCase().includes(searchTerm.toLowerCase())
  );

  if (loading) {
    return <div className="loading">Yükleniyor...</div>;
  }

  return (
    <div className="business-customers">
      <div className="customers-header">
        <div>
          <h1>Müşteri Yönetimi</h1>
          <p>Müşterilerinizi ve ilişkilerinizi yönetin</p>
        </div>
        <div className="customers-actions">
          <button className="btn btn-secondary" onClick={() => openTagModal()}>
            + Etiket Oluştur
          </button>
        </div>
      </div>

      {message.text && (
        <div className={`alert alert-${message.type}`}>
          {message.text}
        </div>
      )}

      {!showCustomerDetail ? (
        <>
          <div className="customers-search">
            <input
              type="text"
              placeholder="İsim, telefon veya e-posta ile ara..."
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
              className="search-input"
            />
          </div>

          {filteredCustomers.length === 0 ? (
            <div className="empty-state">
              <p>{searchTerm ? 'Sonuç bulunamadı' : 'Henüz müşteri yok'}</p>
            </div>
          ) : (
            <div className="customers-list">
              {filteredCustomers.map((customer) => (
                <div key={customer.id} className="customer-card" onClick={() => loadCustomerDetail(customer.id)}>
                  <div className="customer-avatar">
                    {customer.name?.charAt(0)?.toUpperCase() || '?'}
                  </div>
                  <div className="customer-info">
                    <h3>{customer.name || 'İsimsiz'}</h3>
                    <p className="customer-phone">📱 {customer.phone || 'Telefon yok'}</p>
                    {customer.email && <p className="customer-email">✉️ {customer.email}</p>}
                  </div>
                  <div className="customer-stats">
                    {customer.totalVisits > 0 && (
                      <span className="stat-badge">📅 {customer.totalVisits} randevu</span>
                    )}
                  </div>
                  <button className="btn-expand">→</button>
                </div>
              ))}
            </div>
          )}

          {totalPages > 1 && (
            <div className="pagination">
              <button
                onClick={() => setPage(p => Math.max(0, p - 1))}
                disabled={page === 0}
                className="pagination-btn"
              >
                Önceki
              </button>
              <span className="pagination-info">
                Sayfa {page + 1} / {totalPages}
              </span>
              <button
                onClick={() => setPage(p => Math.min(totalPages - 1, p + 1))}
                disabled={page >= totalPages - 1}
                className="pagination-btn"
              >
                Sonraki
              </button>
            </div>
          )}
        </>
      ) : (
        <div className="customer-detail-view">
          <button className="btn-back" onClick={() => setShowCustomerDetail(false)}>
            ← Müşteri Listesine Dön
          </button>

          {customerDetail && (
            <div className="detail-content">
              <div className="detail-header">
                <div className="detail-avatar">
                  {customerDetail.name?.charAt(0)?.toUpperCase() || '?'}
                </div>
                <div className="detail-info">
                  <h2>{customerDetail.name || 'İsimsiz'}</h2>
                  <p className="detail-phone">📱 {customerDetail.phone || 'Telefon yok'}</p>
                  {customerDetail.email && <p className="detail-email">✉️ {customerDetail.email}</p>}
                  {customerDetail.birthday && (
                    <p className="detail-birthday">🎂 {new Date(customerDetail.birthday).toLocaleDateString('tr-TR')}</p>
                  )}
                </div>
                <div className="detail-stats">
                  <div className="stat-card">
                    <span className="stat-value">{customerDetail.totalVisits || 0}</span>
                    <span className="stat-label">Toplam Randevu</span>
                  </div>
                  {customerDetail.totalSpent && (
                    <div className="stat-card">
                      <span className="stat-value">₺{customerDetail.totalSpent}</span>
                      <span className="stat-label">Toplam Harcama</span>
                    </div>
                  )}
                </div>
              </div>

              {/* Tags Section */}
              <div className="detail-section">
                <div className="section-header">
                  <h3>Etiketler</h3>
                  <button className="btn btn-small" onClick={openAssignTagModal}>
                    + Etiket Ekle
                  </button>
                </div>
                {customerTags.length === 0 ? (
                  <p className="no-data">Etiket yok</p>
                ) : (
                  <div className="tags-list">
                    {customerTags.map((tag) => (
                      <span
                        key={tag.id}
                        className="customer-tag"
                        style={{ backgroundColor: tag.color + '40', color: tag.color }}
                        onClick={() => toggleTagAssignment(tag.id)}
                      >
                        {tag.name} ×
                      </span>
                    ))}
                  </div>
                )}
              </div>

              {/* Notes Section */}
              <div className="detail-section">
                <div className="section-header">
                  <h3>Notlar</h3>
                  <button className="btn btn-small" onClick={() => openNoteModal()}>
                    + Not Ekle
                  </button>
                </div>
                {customerNotes.length === 0 ? (
                  <p className="no-data">Not yok</p>
                ) : (
                  <div className="notes-list">
                    {customerNotes.map((note) => (
                      <div key={note.id} className="note-card">
                        <p>{note.content}</p>
                        <div className="note-footer">
                          <span className="note-date">
                            {new Date(note.createdAt).toLocaleString('tr-TR')}
                          </span>
                          <div className="note-actions">
                            <button onClick={() => openNoteModal(note)} className="btn-icon">✏️</button>
                            <button onClick={() => confirmDeleteNote(note)} className="btn-icon">🗑️</button>
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>
          )}
        </div>
      )}

      {/* Note Modal */}
      {showNoteModal && (
        <div className="modal-overlay" onClick={closeNoteModal}>
          <div className="modal-container" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{editingNote ? 'Not Düzenle' : 'Yeni Not'}</h3>
              <button className="modal-close" onClick={closeNoteModal}>×</button>
            </div>
            <div className="modal-body">
              <textarea
                value={noteForm.content}
                onChange={(e) => setNoteForm({ content: e.target.value })}
                placeholder="Müşteri hakkında not..."
                className="form-textarea"
                rows="5"
              />
              <div className="modal-footer">
                <button className="btn btn-secondary" onClick={closeNoteModal}>İptal</button>
                <button className="btn btn-primary" onClick={saveNote}>Kaydet</button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Tag Modal */}
      {showTagModal && (
        <div className="modal-overlay" onClick={closeTagModal}>
          <div className="modal-container" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{tagForm.id ? 'Etiket Düzenle' : 'Yeni Etiket'}</h3>
              <button className="modal-close" onClick={closeTagModal}>×</button>
            </div>
            <div className="modal-body">
              <div className="form-group">
                <label>Etiket Adı</label>
                <input
                  type="text"
                  value={tagForm.name}
                  onChange={(e) => setTagForm({ ...tagForm, name: e.target.value })}
                  className="form-input"
                  placeholder="Örn: VIP"
                  required
                />
              </div>
              <div className="form-group">
                <label>Renk</label>
                <input
                  type="color"
                  value={tagForm.color}
                  onChange={(e) => setTagForm({ ...tagForm, color: e.target.value })}
                  className="color-input"
                />
              </div>
              <div className="form-group">
                <label>Açıklama</label>
                <input
                  type="text"
                  value={tagForm.description}
                  onChange={(e) => setTagForm({ ...tagForm, description: e.target.value })}
                  className="form-input"
                  placeholder="Opsiyonel açıklama"
                />
              </div>
              <div className="modal-footer">
                <button className="btn btn-secondary" onClick={closeTagModal}>İptal</button>
                <button className="btn btn-primary" onClick={saveTag}>Kaydet</button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Assign Tag Modal */}
      {showAssignTagModal && (
        <div className="modal-overlay" onClick={closeAssignTagModal}>
          <div className="modal-container" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h3>Etiket Ata</h3>
              <button className="modal-close" onClick={closeAssignTagModal}>×</button>
            </div>
            <div className="modal-body">
              {tags.length === 0 ? (
                <p className="no-data">Önce etiket oluşturun</p>
              ) : (
                <div className="tags-assign-list">
                  {tags.map((tag) => {
                    const isAssigned = customerTags.some(t => t.id === tag.id);
                    return (
                      <label key={tag.id} className="tag-assign-item">
                        <input
                          type="checkbox"
                          checked={isAssigned}
                          onChange={() => toggleTagAssignment(tag.id)}
                        />
                        <span
                          className="tag-assign-label"
                          style={{ backgroundColor: tag.color + '40', color: tag.color }}
                        >
                          {tag.name}
                        </span>
                      </label>
                    );
                  })}
                </div>
              )}
              <div className="modal-footer">
                <button className="btn btn-primary" onClick={closeAssignTagModal}>Kapat</button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Delete Confirmation */}
      <ConfirmModal
        isOpen={deleteModal.show}
        title={deleteModal.type === 'tag' ? 'Etiket Sil' : 'Not Sil'}
        message={deleteModal.type === 'tag' ? `Bu etiketi silmek istediğinizden emin misiniz?` : 'Bu notu silmek istediğinizden emin misiniz?'}
        onConfirm={handleDelete}
        onCancel={() => setDeleteModal({ show: false, type: '', id: null, name: '' })}
        confirmText="Evet, Sil"
        type="danger"
      />
    </div>
  );
};

export default BusinessCustomers;
