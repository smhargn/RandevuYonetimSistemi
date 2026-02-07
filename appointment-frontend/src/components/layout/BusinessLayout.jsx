import { useState } from 'react';
import { Outlet, Link, useNavigate } from 'react-router-dom';
import { Menu, Search, Bell, User, ChevronDown, LogOut } from 'lucide-react';
import Sidebar from './Sidebar';
import { useAuth } from '../../contexts/AuthContext';
import './BusinessLayout.css';

const BusinessLayout = () => {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [profileOpen, setProfileOpen] = useState(false);
  const navigate = useNavigate();
  const { logout, user } = useAuth();

  const toggleSidebar = () => setSidebarOpen(!sidebarOpen);
  const closeSidebar = () => setSidebarOpen(false);
  const toggleProfile = () => setProfileOpen(!profileOpen);

  const handleProfileNameClick = (e) => {
    e.stopPropagation();
    navigate('/business/dashboard');
  };

  const handleProfileRoleClick = (e) => {
    e.stopPropagation();
    navigate('/business/dashboard/settings');
  };

  const handleProfileClick = () => {
    navigate('/business/dashboard/settings');
    setProfileOpen(false);
  };

  const handleLogout = () => {
    logout();
    navigate('/business/login');
    setProfileOpen(false);
  };

  const closeDropdown = () => setProfileOpen(false);

  return (
    <div className="business-layout">
      <Sidebar isOpen={sidebarOpen} onClose={closeSidebar} />

      <div className="business-main">
        {/* Header */}
        <header className="business-header">
          <div className="header-left">
            <button className="menu-toggle" onClick={toggleSidebar} aria-label="Toggle menu">
              <Menu size={24} strokeWidth={2} />
            </button>

            <div className="search-bar">
              <Search size={18} className="search-icon" strokeWidth={2} />
              <input
                type="text"
                placeholder="Ara..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="search-input"
              />
            </div>
          </div>

          <div className="header-right">
            <button className="header-btn notification-btn">
              <Bell size={20} strokeWidth={2} />
              <span className="notification-badge">3</span>
            </button>

            <div className="header-divider"></div>

            <div className="user-profile">
              <button className="profile-btn" onClick={toggleProfile}>
                <div className="avatar-sm">
                  <User size={16} strokeWidth={2} />
                </div>
                <div className="profile-info">
                  <span className="profile-name" onClick={handleProfileNameClick}>İşletme Paneli</span>
                  <span className="profile-role" onClick={handleProfileRoleClick}>Admin</span>
                </div>
                <ChevronDown size={16} strokeWidth={2} className="chevron" />
              </button>

              {profileOpen && (
                <div className="profile-dropdown">
                  <button className="dropdown-item" onClick={handleProfileClick}>
                    <User size={16} strokeWidth={2} />
                    <span>Profil</span>
                  </button>
                  <button className="dropdown-item" onClick={handleLogout}>
                    <LogOut size={16} strokeWidth={2} />
                    <span>Çıkış Yap</span>
                  </button>
                </div>
              )}
            </div>
          </div>
        </header>

        {/* Main Content */}
        <main className="business-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
};

export default BusinessLayout;
