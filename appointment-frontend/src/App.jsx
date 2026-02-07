import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './contexts/AuthContext';
import BusinessLayout from './components/layout/BusinessLayout';
import UserLayout from './components/layout/UserLayout';

// Public Pages
import Home from './pages/Home';
import BusinessLogin from './pages/BusinessLogin';
import BusinessRegister from './pages/BusinessRegister';
import UserLogin from './pages/UserLogin';

// Business Pages
import BusinessDashboard from './pages/BusinessDashboard';
import DashboardOverview from './pages/business/DashboardOverview';
import BusinessAppointments from './pages/business/BusinessAppointments';
import BusinessTimeSlots from './pages/business/BusinessTimeSlots';
import BusinessServices from './pages/business/BusinessServices';
import BusinessEmployees from './pages/business/BusinessEmployees';
import BusinessBranches from './pages/business/BusinessBranches';
import BusinessCalendar from './pages/business/BusinessCalendar';
import BusinessCustomers from './pages/business/BusinessCustomers';
import BusinessReports from './pages/business/BusinessReports';
import BusinessSettings from './pages/business/BusinessSettings';

// User Pages
import UserDashboard from './pages/UserDashboard';
import UserBookAppointment from './pages/user/UserBookAppointment';
import UserAppointments from './pages/user/UserAppointments';
import UserProfile from './pages/user/UserProfile';

import './index.css';

function AppRoutes() {
  const { isAuthenticated, isBusiness, isUser } = useAuth();

  return (
    <Routes>
      {/* Public Routes */}
      <Route path="/" element={<Home />} />

      {/* Business Routes */}
      <Route path="/business/login" element={<BusinessLogin />} />
      <Route path="/business/register" element={<BusinessRegister />} />

      {/* Business Dashboard - Protected with nested routes */}
      <Route path="/business/dashboard" element={
        isBusiness ? (
          <BusinessLayout />
        ) : (
          <Navigate to="/business/login" replace />
        )
      }>
        <Route index element={<DashboardOverview />} />
        <Route path="appointments" element={<BusinessAppointments />} />
        <Route path="slots" element={<BusinessTimeSlots />} />
        <Route path="services" element={<BusinessServices />} />
        <Route path="employees" element={<BusinessEmployees />} />
        <Route path="branches" element={<BusinessBranches />} />
        <Route path="calendar" element={<BusinessCalendar />} />
        <Route path="customers" element={<BusinessCustomers />} />
        <Route path="reports" element={<BusinessReports />} />
        <Route path="settings" element={<BusinessSettings />} />
      </Route>

      {/* User Routes */}
      <Route path="/user/login" element={<UserLogin />} />

      {/* User Dashboard - Protected with nested routes */}
      <Route path="/user/dashboard" element={
        isUser ? (
          <UserLayout />
        ) : (
          <Navigate to="/user/login" replace />
        )
      }>
        <Route index element={<UserAppointments />} />
        <Route path="book-appointment" element={<UserBookAppointment />} />
        <Route path="my-appointments" element={<UserAppointments />} />
        <Route path="profile" element={<UserProfile />} />
      </Route>

      {/* Catch all - redirect to home */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

function App() {
  return (
    <AuthProvider>
      <Router>
        <AppRoutes />
      </Router>
    </AuthProvider>
  );
}

export default App;
