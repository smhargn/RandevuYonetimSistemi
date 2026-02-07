import { useState, useEffect } from 'react';
import { reportApi } from '../../api/api';
import StatsCard from '../../components/common/StatsCard';
import './BusinessReports.css';

const BusinessReports = () => {
  const [summary, setSummary] = useState(null);
  const [appointmentsReport, setAppointmentsReport] = useState(null);
  const [revenueReport, setRevenueReport] = useState(null);
  const [serviceReport, setServiceReport] = useState(null);
  const [loading, setLoading] = useState(true);
  const [dateRange, setDateRange] = useState({ startDate: '', endDate: '' });
  const [activeTab, setActiveTab] = useState('overview');

  useEffect(() => {
    loadDashboardData();
  }, []);

  const loadDashboardData = async () => {
    try {
      const summaryRes = await reportApi.getDashboardSummary('month');
      setSummary(summaryRes.data);
    } catch (error) {
      // Error loading report data
    } finally {
      setLoading(false);
    }
  };

  const loadDetailedReports = async () => {
    if (!dateRange.startDate || !dateRange.endDate) return;

    try {
      const params = {
        startDate: dateRange.startDate,
        endDate: dateRange.endDate,
      };

      const [appointmentsRes, revenueRes, serviceRes] = await Promise.all([
        reportApi.getAppointmentsReport(params),
        reportApi.getRevenueReport(params),
        reportApi.getServicePopularity(params),
      ]);

      setAppointmentsReport(appointmentsRes.data);
      setRevenueReport(revenueRes.data);
      setServiceReport(serviceRes.data);
    } catch (error) {
      // Error loading detailed reports
    }
  };

  const handleDateChange = (e) => {
    setDateRange({ ...dateRange, [e.target.name]: e.target.value });
  };

  const handleApplyDateRange = () => {
    loadDetailedReports();
  };

  const handlePeriodChange = async (period) => {
    try {
      const response = await reportApi.getDashboardSummary(period);
      setSummary(response.data);
    } catch (error) {
      // Error loading summary data
    }
  };

  if (loading) {
    return <div className="loading">Yükleniyor...</div>;
  }

  return (
    <div className="business-reports">
      <div className="reports-header">
        <h1>Raporlar ve Analitik</h1>
        <p>İşletmenizin performansını takip edin</p>
      </div>

      <div className="reports-tabs">
        <button
          className={`tab ${activeTab === 'overview' ? 'active' : ''}`}
          onClick={() => setActiveTab('overview')}
        >
          Genel Bakış
        </button>
        <button
          className={`tab ${activeTab === 'appointments' ? 'active' : ''}`}
          onClick={() => setActiveTab('appointments')}
        >
          Randevular
        </button>
        <button
          className={`tab ${activeTab === 'revenue' ? 'active' : ''}`}
          onClick={() => setActiveTab('revenue')}
        >
          Gelir
        </button>
        <button
          className={`tab ${activeTab === 'services' ? 'active' : ''}`}
          onClick={() => setActiveTab('services')}
        >
          Hizmetler
        </button>
      </div>

      {activeTab === 'overview' && (
        <div className="reports-content">
          <div className="period-selector">
            <span>Periyot:</span>
            <button onClick={() => handlePeriodChange('today')} className="period-btn">Bugün</button>
            <button onClick={() => handlePeriodChange('week')} className="period-btn">Bu Hafta</button>
            <button onClick={() => handlePeriodChange('month')} className="period-btn active">Bu Ay</button>
            <button onClick={() => handlePeriodChange('year')} className="period-btn">Bu Yıl</button>
          </div>

          <div className="stats-grid">
            <StatsCard
              icon="📅"
              title="Toplam Randevu"
              value={summary?.totalAppointments || 0}
              color="blue"
            />
            <StatsCard
              icon="⏳"
              title="Bekleyen"
              value={summary?.pendingAppointments || 0}
              color="orange"
            />
            <StatsCard
              icon="✅"
              title="Onaylanan"
              value={summary?.confirmedAppointments || 0}
              color="green"
            />
            <StatsCard
              icon="❌"
              title="İptal"
              value={summary?.cancelledAppointments || 0}
              color="red"
            />
            <StatsCard
              icon="💰"
              title="Toplam Gelir"
              value={`₺${summary?.revenue || 0}`}
              color="purple"
            />
            <StatsCard
              icon="📈"
              title="Bugünkü Gelir"
              value={`₺${summary?.todayRevenue || 0}`}
              color="green"
            />
          </div>
        </div>
      )}

      {activeTab === 'appointments' && (
        <div className="reports-content">
          <div className="date-range-picker">
            <h3>Randevu Raporu</h3>
            <div className="date-inputs">
              <input
                type="date"
                name="startDate"
                value={dateRange.startDate}
                onChange={handleDateChange}
                className="date-input"
              />
              <span>-</span>
              <input
                type="date"
                name="endDate"
                value={dateRange.endDate}
                onChange={handleDateChange}
                className="date-input"
              />
              <button onClick={handleApplyDateRange} className="btn btn-primary">
                Uygula
              </button>
            </div>
          </div>

          {appointmentsReport ? (
            <div className="report-details">
              <div className="report-summary">
                <div className="report-item">
                  <span className="report-label">Toplam Randevu:</span>
                  <span className="report-value">{appointmentsReport.totalAppointments || 0}</span>
                </div>
                <div className="report-item">
                  <span className="report-label">Tamamlanan:</span>
                  <span className="report-value text-green">{appointmentsReport.completedAppointments || 0}</span>
                </div>
                <div className="report-item">
                  <span className="report-label">İptal Edilen:</span>
                  <span className="report-value text-red">{appointmentsReport.cancelledAppointments || 0}</span>
                </div>
                <div className="report-item">
                  <span className="report-label">Ortalama No-Show:</span>
                  <span className="report-value">%{appointmentsReport.noShowRate || 0}</span>
                </div>
              </div>
            </div>
          ) : (
            <div className="no-data">
              <p>Raporu görmek için tarih aralığı seçin</p>
            </div>
          )}
        </div>
      )}

      {activeTab === 'revenue' && (
        <div className="reports-content">
          <div className="date-range-picker">
            <h3>Gelir Raporu</h3>
            <div className="date-inputs">
              <input
                type="date"
                name="startDate"
                value={dateRange.startDate}
                onChange={handleDateChange}
                className="date-input"
              />
              <span>-</span>
              <input
                type="date"
                name="endDate"
                value={dateRange.endDate}
                onChange={handleDateChange}
                className="date-input"
              />
              <button onClick={handleApplyDateRange} className="btn btn-primary">
                Uygula
              </button>
            </div>
          </div>

          {revenueReport ? (
            <div className="report-details">
              <div className="revenue-cards">
                <div className="revenue-card">
                  <h4>Toplam Gelir</h4>
                  <p className="revenue-amount">₺{revenueReport.totalRevenue || 0}</p>
                </div>
                <div className="revenue-card">
                  <h4>Ortalama Randevu Tutarı</h4>
                  <p className="revenue-amount">₺{revenueReport.averageRevenue || 0}</p>
                </div>
              </div>

              {revenueReport.dailyRevenue && revenueReport.dailyRevenue.length > 0 && (
                <div className="chart-container">
                  <h4>Günlük Gelir</h4>
                  <div className="bar-chart">
                    {revenueReport.dailyRevenue.map((item, index) => (
                      <div key={index} className="bar-item">
                        <div
                          className="bar"
                          style={{ height: `${Math.min(100, (item.amount / (revenueReport.totalRevenue || 1)) * 100 * 10)}%` }}
                        />
                        <span className="bar-label">{new Date(item.date).toLocaleDateString('tr-TR', { day: 'numeric', month: 'short' })}</span>
                      </div>
                    ))}
                  </div>
                </div>
              )}
            </div>
          ) : (
            <div className="no-data">
              <p>Raporu görmek için tarih aralığı seçin</p>
            </div>
          )}
        </div>
      )}

      {activeTab === 'services' && (
        <div className="reports-content">
          <div className="date-range-picker">
            <h3>Hizmet Popülaritesi</h3>
            <div className="date-inputs">
              <input
                type="date"
                name="startDate"
                value={dateRange.startDate}
                onChange={handleDateChange}
                className="date-input"
              />
              <span>-</span>
              <input
                type="date"
                name="endDate"
                value={dateRange.endDate}
                onChange={handleDateChange}
                className="date-input"
              />
              <button onClick={handleApplyDateRange} className="btn btn-primary">
                Uygula
              </button>
            </div>
          </div>

          {serviceReport ? (
            <div className="report-details">
              {serviceReport.serviceStats && serviceReport.serviceStats.length > 0 ? (
                <div className="services-ranking">
                  {serviceReport.serviceStats.map((service, index) => (
                    <div key={service.serviceId || index} className="service-rank-item">
                      <div className="rank-number">{index + 1}</div>
                      <div className="rank-info">
                        <h4>{service.serviceName || 'Bilinmeyen Hizmet'}</h4>
                        <p>{service.bookingCount || 0} randevu</p>
                      </div>
                      <div className="rank-revenue">
                        ₺{service.revenue || 0}
                      </div>
                      <div className="rank-bar">
                        <div
                          className="rank-bar-fill"
                          style={{ width: `${(service.bookingCount / (serviceReport.serviceStats[0].bookingCount || 1)) * 100}%` }}
                        />
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="no-data">
                  <p>Bu tarih aralığında veri bulunmuyor</p>
                </div>
              )}
            </div>
          ) : (
            <div className="no-data">
              <p>Raporu görmek için tarih aralığı seçin</p>
            </div>
          )}
        </div>
      )}
    </div>
  );
};

export default BusinessReports;
