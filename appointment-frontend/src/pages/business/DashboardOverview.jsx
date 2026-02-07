import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  Calendar,
  Clock,
  CheckCircle2,
  DollarSign,
  Users,
  Sparkles,
  Clock as ClockIcon,
  ArrowRight,
  Plus,
  TrendingUp,
  Stethoscope,
  Building2
} from 'lucide-react';
import { businessApi, reportApi } from '../../api/api';
import StatsCard from '../../components/common/StatsCard';
import StatusBadge from '../../components/common/StatusBadge';
import './DashboardOverview.css';

const DashboardOverview = () => {
  const [summary, setSummary] = useState(null);
  const [recentAppointments, setRecentAppointments] = useState([]);
  const [todaySlots, setTodaySlots] = useState([]);
  const [loading, setLoading] = useState(true);
  const [business, setBusiness] = useState(null);

  useEffect(() => {
    loadDashboardData();
  }, []);

  const loadDashboardData = async () => {
    try {
      const [summaryRes, appointmentsRes, slotsRes, profileRes] = await Promise.all([
        reportApi.getDashboardSummary('today'),
        businessApi.getAppointments({ page: 0, size: 5, sortBy: 'createdAt', sortDir: 'desc' }),
        businessApi.getTimeSlots(),
        businessApi.getProfile(),
      ]);

      setSummary(summaryRes.data);
      setRecentAppointments(appointmentsRes.data.content || appointmentsRes.data);
      setBusiness(profileRes.data);

      // Filter today's slots
      const today = new Date().toISOString().split('T')[0];
      const todaySlotsData = slotsRes.data.filter(slot => slot.date === today);
      setTodaySlots(todaySlotsData);
    } catch (error) {
      // Error loading dashboard data
    } finally {
      setLoading(false);
    }
  };

  const handleStatusUpdate = async (appointmentId, status) => {
    try {
      await businessApi.updateAppointmentStatus(appointmentId, status);
      // Reload data
      const appointmentsRes = await businessApi.getAppointments({ page: 0, size: 5, sortBy: 'createdAt', sortDir: 'desc' });
      setRecentAppointments(appointmentsRes.data.content || appointmentsRes.data);
      const summaryRes = await reportApi.getDashboardSummary('today');
      setSummary(summaryRes.data);
    } catch (error) {
      // Error updating status
    }
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner"></div>
        <p>Yükleniyor...</p>
      </div>
    );
  }

  const quickActions = [
    { icon: Clock, label: 'Randevu Saati Ekle', path: '/business/dashboard/slots', color: 'blue' },
    { icon: Sparkles, label: 'Hizmet Ekle', path: '/business/dashboard/services', color: 'purple' },
    { icon: Users, label: 'Çalışan Ekle', path: '/business/dashboard/employees', color: 'green' },
    { icon: TrendingUp, label: 'Raporları Gör', path: '/business/dashboard/reports', color: 'orange' },
  ];

  const tips = [
    { icon: '💡', text: 'Müşterilerinize daha iyi hizmet vermek için hizmetlerinizi detaylı şekilde tanımlayın.' },
    { icon: '📅', text: 'Düzenli randevu saatleri oluşturarak müşteri kaybını önleyin.' },
    { icon: '⭐', text: 'VIP müşterilerinizi etiketleyerek özel takip edin.' },
  ];

  return (
    <div className="dashboard-overview fade-in">
      {/* Header */}
      <div className="dashboard-header">
        <div className="header-content">
          <div className="header-welcome">
            <div className="welcome-icon">
              <Stethoscope size={24} strokeWidth={2} />
            </div>
            <div className="welcome-text">
              <h1>Hoş Geldiniz{business?.name ? `, ${business.name}` : ''}!</h1>
              <p>İşletmenizin günlük özeti</p>
            </div>
          </div>
          <div className="header-meta">
            <div className="business-code-card">
              <span className="code-label">İşletme Kodu</span>
              <span className="code-value">{business?.businessCode || '---'}</span>
            </div>
          </div>
        </div>
      </div>

      {/* Stats Grid */}
      <div className="stats-grid">
        <StatsCard
          icon={Calendar}
          title="Bugünkü Randevular"
          value={summary?.todayAppointments || 0}
          color="blue"
        />
        <StatsCard
          icon={Clock}
          title="Bekleyen"
          value={summary?.pendingAppointments || 0}
          color="orange"
        />
        <StatsCard
          icon={CheckCircle2}
          title="Onaylanan"
          value={summary?.confirmedAppointments || 0}
          color="green"
        />
        <StatsCard
          icon={DollarSign}
          title="Bugünkü Gelir"
          value={`₺${summary?.todayRevenue || 0}`}
          color="purple"
        />
      </div>

      {/* Dashboard Grid */}
      <div className="dashboard-grid">
        {/* Recent Appointments */}
        <div className="dashboard-card appointments-card">
          <div className="card-header">
            <div className="card-title-group">
              <div className="card-icon appointments-icon">
                <Calendar size={20} strokeWidth={2} />
              </div>
              <div>
                <h3>Son Randevular</h3>
                <p className="card-subtitle">En son oluşturulan randevular</p>
              </div>
            </div>
            <Link to="/business/dashboard/appointments" className="view-all-btn">
              Tümünü Gör
              <ArrowRight size={16} strokeWidth={2} />
            </Link>
          </div>

          {recentAppointments.length === 0 ? (
            <div className="card-empty">
              <Building2 size={48} strokeWidth={1.5} className="empty-icon" />
              <p>Henüz randevu yok</p>
              <Link to="/business/dashboard/slots" className="btn btn-primary">
                <Plus size={16} strokeWidth={2} />
                İlk Randevu Saatini Oluştur
              </Link>
            </div>
          ) : (
            <div className="appointments-list">
              {recentAppointments.slice(0, 5).map((appointment) => (
                <div key={appointment.id} className="appointment-item">
                  <div className="appointment-avatar">
                    <Users size={18} strokeWidth={2} />
                  </div>
                  <div className="appointment-info">
                    <span className="appointment-name">{appointment.userName || 'Misafir'}</span>
                    <span className="appointment-date">
                      {new Date(appointment.slotDate).toLocaleDateString('tr-TR', {
                        day: 'numeric',
                        month: 'short',
                        year: 'numeric'
                      })} • {appointment.slotStartTime}
                    </span>
                  </div>
                  <div className="appointment-status-actions">
                    <StatusBadge status={appointment.status} />
                    {appointment.status === 'PENDING' && (
                      <div className="quick-actions">
                        <button
                          onClick={() => handleStatusUpdate(appointment.id, 'CONFIRMED')}
                          className="action-btn action-confirm"
                          title="Onayla"
                        >
                          <CheckCircle2 size={16} strokeWidth={2} />
                        </button>
                      </div>
                    )}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Today's Slots */}
        <div className="dashboard-card slots-card">
          <div className="card-header">
            <div className="card-title-group">
              <div className="card-icon slots-icon">
                <ClockIcon size={20} strokeWidth={2} />
              </div>
              <div>
                <h3>Bugünkü Randevu Saatleri</h3>
                <p className="card-subtitle">Müsaitlik durumları</p>
              </div>
            </div>
            <Link to="/business/dashboard/slots" className="view-all-btn">
              Yönet
              <ArrowRight size={16} strokeWidth={2} />
            </Link>
          </div>

          {todaySlots.length === 0 ? (
            <div className="card-empty">
              <ClockIcon size={48} strokeWidth={1.5} className="empty-icon" />
              <p>Bugün için randevu saati yok</p>
              <Link to="/business/dashboard/slots" className="btn btn-primary">
                <Plus size={16} strokeWidth={2} />
                Saat Ekle
              </Link>
            </div>
          ) : (
            <div className="slots-list">
              {todaySlots.map((slot) => (
                <div key={slot.id} className="slot-item">
                  <div className="slot-time">
                    <ClockIcon size={16} strokeWidth={2} />
                    <span>{slot.startTime} - {slot.endTime}</span>
                  </div>
                  <div className="slot-capacity">
                    <div className="capacity-dots">
                      {Array.from({ length: slot.capacity }).map((_, i) => (
                        <span
                          key={i}
                          className={`capacity-dot ${i < (slot.bookedCount || 0) ? 'filled' : ''}`}
                        />
                      ))}
                    </div>
                    <span className="capacity-text">
                      <strong>{slot.bookedCount || 0}</strong> / {slot.capacity}
                    </span>
                  </div>
                  <div className="slot-bar">
                    <div
                      className="slot-bar-fill"
                      style={{
                        width: `${((slot.bookedCount || 0) / slot.capacity) * 100}%`,
                      }}
                    />
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Quick Actions */}
        <div className="dashboard-card quick-actions-card">
          <div className="card-header">
            <div className="card-title-group">
              <div className="card-icon quick-icon">
                <Sparkles size={20} strokeWidth={2} />
              </div>
              <div>
                <h3>Hızlı İşlemler</h3>
                <p className="card-subtitle">Sık kullanılan özellikler</p>
              </div>
            </div>
          </div>
          <div className="quick-actions-grid">
            {quickActions.map((action) => (
              <Link key={action.path} to={action.path} className={`quick-action quick-action-${action.color}`}>
                <action.icon size={24} strokeWidth={2} className="quick-action-icon" />
                <span className="quick-action-label">{action.label}</span>
                <ArrowRight size={16} strokeWidth={2} className="quick-action-arrow" />
              </Link>
            ))}
          </div>
        </div>

        {/* Tips */}
        <div className="dashboard-card tips-card">
          <div className="card-header">
            <div className="card-title-group">
              <div className="card-icon tips-icon">
                <TrendingUp size={20} strokeWidth={2} />
              </div>
              <div>
                <h3>İpuçları</h3>
                <p className="card-subtitle">Verimlilik önerileri</p>
              </div>
            </div>
          </div>
          <div className="tips-list">
            {tips.map((tip, index) => (
              <div key={index} className="tip-item">
                <span className="tip-icon">{tip.icon}</span>
                <p>{tip.text}</p>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};

export default DashboardOverview;
