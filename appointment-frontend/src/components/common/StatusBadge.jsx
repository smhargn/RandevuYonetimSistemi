import './StatusBadge.css';

const StatusBadge = ({ status }) => {
  const statusConfig = {
    PENDING: { label: 'Bekliyor', className: 'status-pending' },
    CONFIRMED: { label: 'Onaylandı', className: 'status-confirmed' },
    CANCELLED: { label: 'İptal', className: 'status-cancelled' },
    active: { label: 'Aktif', className: 'status-active' },
    inactive: { label: 'Pasif', className: 'status-inactive' },
  };

  const config = statusConfig[status] || { label: status, className: '' };

  return (
    <span className={`status-badge ${config.className}`}>
      {config.label}
    </span>
  );
};

export default StatusBadge;
