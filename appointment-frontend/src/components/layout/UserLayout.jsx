import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { Calendar, PlusCircle, User as UserIcon, LogOut, Menu, X, Bell } from 'lucide-react';
import { useAuth } from '../../contexts/AuthContext';
import { useState } from 'react';
import './UserLayout.css';

const UserLayout = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const handleLogout = () => {
    logout();
    navigate('/user/login');
  };

  const navItems = [
    { path: '/user/dashboard', icon: Calendar, label: 'Randevularım' },
    { path: '/user/dashboard/book-appointment', icon: PlusCircle, label: 'Randevu Al' },
    { path: '/user/dashboard/profile', icon: UserIcon, label: 'Profil' },
  ];

  return (
    <div className="user-layout">
      {/* Header */}
      <header className="user-header">
        <div className="user-header-content">
          <div className="header-left">
            <button
              className="mobile-menu-btn"
              onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
            >
              {mobileMenuOpen ? <X size={24} /> : <Menu size={24} />}
            </button>
            <div className="logo">
              <div className="logo-icon">
                <Calendar size={24} strokeWidth={2} />
              </div>
              <div className="logo-text">
                <h1>Randevu</h1>
                <span>Sistemi</span>
              </div>
            </div>
          </div>

          <div className="header-right">
            <button className="notification-btn">
              <Bell size={20} strokeWidth={2} />
            </button>
            <div className="user-info">
              <div className="user-avatar">
                <UserIcon size={18} strokeWidth={2} />
              </div>
              <span className="user-name">{user?.name || 'Misafir'}</span>
              <button className="logout-btn" onClick={handleLogout} title="Çıkış">
                <LogOut size={18} strokeWidth={2} />
              </button>
            </div>
          </div>
        </div>
      </header>

      {/* Navigation */}
      <nav className={`user-nav ${mobileMenuOpen ? 'open' : ''}`}>
        <div className="nav-container">
          {navItems.map((item) => (
            <NavLink
              key={item.path}
              to={item.path}
              className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
              onClick={() => setMobileMenuOpen(false)}
            >
              <item.icon size={18} strokeWidth={2} className="nav-icon" />
              <span>{item.label}</span>
            </NavLink>
          ))}
        </div>
      </nav>

      {/* Main Content */}
      <main className="user-content">
        <Outlet />
      </main>
    </div>
  );
};

export default UserLayout;
