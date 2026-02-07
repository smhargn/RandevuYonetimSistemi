import { NavLink, useLocation } from 'react-router-dom';
import {
  LayoutDashboard,
  Calendar,
  Clock,
  Sparkles,
  Users,
  Building,
  CalendarDays,
  User,
  BarChart3,
  Settings,
  LogOut,
  X,
  ChevronRight,
  Stethoscope
} from 'lucide-react';
import './Sidebar.css';

const Sidebar = ({ isOpen, onClose }) => {
  const location = useLocation();

  const menuItems = [
    { path: '/business/dashboard', icon: LayoutDashboard, label: 'Genel Bakış' },
    { path: '/business/dashboard/appointments', icon: Calendar, label: 'Randevular' },
    { path: '/business/dashboard/slots', icon: Clock, label: 'Randevu Saatleri' },
    { path: '/business/dashboard/services', icon: Sparkles, label: 'Hizmetler' },
    { path: '/business/dashboard/employees', icon: Users, label: 'Çalışanlar' },
    { path: '/business/dashboard/branches', icon: Building, label: 'Şubeler' },
    { path: '/business/dashboard/calendar', icon: CalendarDays, label: 'Takvim' },
    { path: '/business/dashboard/customers', icon: User, label: 'Müşteriler' },
    { path: '/business/dashboard/reports', icon: BarChart3, label: 'Raporlar' },
    { path: '/business/dashboard/settings', icon: Settings, label: 'Ayarlar' },
  ];

  const isActive = (path) => {
    return location.pathname === path ||
      (path !== '/business/dashboard' && location.pathname.startsWith(path));
  };

  return (
    <>
      <div className={`sidebar-overlay ${isOpen ? 'open' : ''}`} onClick={onClose}></div>
      <aside className={`sidebar ${isOpen ? 'open' : ''}`}>
        {/* Logo Section */}
        <div className="sidebar-logo">
          <div className="logo-icon">
            <Stethoscope size={24} strokeWidth={2} />
          </div>
          <div className="logo-text">
            <h2>Randevu</h2>
            <span>Sistemi</span>
          </div>
          <button className="sidebar-close" onClick={onClose} aria-label="Close sidebar">
            <X size={20} />
          </button>
        </div>

        {/* Navigation */}
        <nav className="sidebar-nav">
          <div className="nav-section">
            <span className="nav-section-title">Menü</span>
            <ul className="nav-list">
              {menuItems.map((item) => (
                <li key={item.path} className="nav-item">
                  <NavLink
                    to={item.path}
                    className={`nav-link ${isActive(item.path) ? 'active' : ''}`}
                    onClick={onClose}
                  >
                    <item.icon size={20} strokeWidth={2} className="nav-icon" />
                    <span className="nav-label">{item.label}</span>
                    {isActive(item.path) && <ChevronRight size={16} className="nav-indicator" />}
                  </NavLink>
                </li>
              ))}
            </ul>
          </div>
        </nav>

        {/* Footer */}
        <div className="sidebar-footer">
          <button className="logout-btn" onClick={() => window.location.href = '/'}>
            <LogOut size={18} strokeWidth={2} />
            <span>Çıkış Yap</span>
          </button>
        </div>
      </aside>
    </>
  );
};

export default Sidebar;
