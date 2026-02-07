import { Outlet } from 'react-router-dom';
import './BusinessDashboard.css';

// BusinessDashboard artık bir routing container
// Tüm iş mantığı ayrı sayfalara taşındı

const BusinessDashboard = () => {
  return <Outlet />;
};

export default BusinessDashboard;
