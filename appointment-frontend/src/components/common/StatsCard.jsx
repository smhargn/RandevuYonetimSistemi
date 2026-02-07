import { TrendingUp, TrendingDown } from 'lucide-react';
import './StatsCard.css';

const StatsCard = ({ icon: Icon, title, value, subtitle, trend, color = 'blue' }) => {
  const colorClasses = {
    blue: 'stats-card-blue',
    green: 'stats-card-green',
    purple: 'stats-card-purple',
    orange: 'stats-card-orange',
    red: 'stats-card-red',
    pink: 'stats-card-pink',
  };

  return (
    <div className={`stats-card ${colorClasses[color] || colorClasses.blue}`}>
      <div className="stats-card-icon">
        <Icon size={24} strokeWidth={2} />
      </div>
      <div className="stats-card-content">
        <h3 className="stats-card-title">{title}</h3>
        <p className="stats-card-value">{value}</p>
        {subtitle && <p className="stats-card-subtitle">{subtitle}</p>}
        {trend !== undefined && (
          <span className={`stats-card-trend ${trend > 0 ? 'positive' : 'negative'}`}>
            {trend > 0 ? <TrendingUp size={14} strokeWidth={2} /> : <TrendingDown size={14} strokeWidth={2} />}
            {Math.abs(trend)}%
          </span>
        )}
      </div>
    </div>
  );
};

export default StatsCard;
