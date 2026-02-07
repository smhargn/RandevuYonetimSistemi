import { Outlet } from 'react-router-dom';
import './UserDashboard.css';

// UserDashboard artık bir routing container
// Tüm iş mantığı ayrı sayfalara taşındı

const UserDashboard = () => {
  return <Outlet />;
};

export default UserDashboard;
