import { useCallback, useEffect, useState } from 'react';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
  Filler,
} from 'chart.js';
import { Line, Doughnut } from 'react-chartjs-2';
import {
  fetchActiveAlerts,
  fetchCurrentStatus,
  fetchLatestFuelMix,
  fetchRecentReadings,
  type Alert,
  type Analytics,
  type Reading,
} from './api';

ChartJS.register(
  CategoryScale,
  LinearScale,
  PointElement,
  LineElement,
  ArcElement,
  Title,
  Tooltip,
  Legend,
  Filler,
);

const POLL_INTERVAL_MS = 60_000;

const FUEL_COLORS: Record<string, string> = {
  GAS: '#fbbf24',
  COAL: '#6b7280',
  RENEWABLE: '#34d399',
  IMPORT: '#3b9eff',
  OTHER_FOSSIL: '#a78bfa',
  PEAT: '#92400e',
};

function formatMw(value: number | undefined | null): string {
  if (value == null) return '—';
  return value.toLocaleString('en-IE', { maximumFractionDigits: 0 });
}

function formatPercent(value: number | undefined | null): string {
  if (value == null) return '—';
  return value.toFixed(1);
}

function formatTime(iso: string): string {
  return new Date(iso).toLocaleString('en-IE', {
    hour: '2-digit',
    minute: '2-digit',
    day: 'numeric',
    month: 'short',
  });
}

function MetricCard({ label, value, unit }: { label: string; value: string; unit?: string }) {
  return (
    <div className="metric-card">
      <div className="label">{label}</div>
      <div>
        <span className="value">{value}</span>
        {unit && <span className="unit">{unit}</span>}
      </div>
    </div>
  );
}

function AlertsPanel({ alerts }: { alerts: Alert[] }) {
  if (alerts.length === 0) {
    return <div className="empty-state">No active alerts</div>;
  }

  return (
    <div className="alerts-list">
      {alerts.map((alert) => (
        <div
          key={alert.id}
          className={`alert-card ${alert.severity === 'CRITICAL' ? 'critical' : ''}`}
        >
          <div className="alert-type">
            {alert.type.replace(/_/g, ' ')} · {alert.severity}
          </div>
          <div className="alert-message">{alert.message}</div>
        </div>
      ))}
    </div>
  );
}

export default function App() {
  const [reading, setReading] = useState<Reading | null>(null);
  const [analytics, setAnalytics] = useState<Analytics | null>(null);
  const [readings, setReadings] = useState<Reading[]>([]);
  const [alerts, setAlerts] = useState<Alert[]>([]);
  const [fuelMix, setFuelMix] = useState<Record<string, number>>({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [lastUpdated, setLastUpdated] = useState<Date | null>(null);

  const loadData = useCallback(async () => {
    try {
      const [status, recent, activeAlerts, mix] = await Promise.all([
        fetchCurrentStatus(),
        fetchRecentReadings(24),
        fetchActiveAlerts(),
        fetchLatestFuelMix(),
      ]);

      setReading(status.latestReading);
      setAnalytics(status.latestAnalytics);
      setReadings(recent);
      setAlerts(activeAlerts);
      setFuelMix(mix);
      setError(null);
      setLastUpdated(new Date());
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load data');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
    const interval = setInterval(loadData, POLL_INTERVAL_MS);
    return () => clearInterval(interval);
  }, [loadData]);

  const demandChartData = {
    labels: readings.map((r) => formatTime(r.timestamp)),
    datasets: [
      {
        label: 'Demand (MW)',
        data: readings.map((r) => r.demandMw),
        borderColor: '#3b9eff',
        backgroundColor: 'rgba(59, 158, 255, 0.1)',
        fill: true,
        tension: 0.3,
        pointRadius: readings.length > 48 ? 0 : 3,
      },
    ],
  };

  const renewableChartData = {
    labels: readings.map((r) => formatTime(r.timestamp)),
    datasets: [
      {
        label: 'Renewable %',
        data: readings.map((r) => r.renewablePercentage),
        borderColor: '#34d399',
        backgroundColor: 'rgba(52, 211, 153, 0.1)',
        fill: true,
        tension: 0.3,
        pointRadius: readings.length > 48 ? 0 : 3,
      },
    ],
  };

  const fuelLabels = Object.keys(fuelMix);
  const fuelChartData = {
    labels: fuelLabels,
    datasets: [
      {
        data: fuelLabels.map((k) => fuelMix[k]),
        backgroundColor: fuelLabels.map((k) => FUEL_COLORS[k] ?? '#8b9cb3'),
        borderWidth: 0,
      },
    ],
  };

  const chartOptions = {
    responsive: true,
    maintainAspectRatio: true,
    plugins: {
      legend: { display: false },
    },
    scales: {
      x: {
        ticks: { color: '#8b9cb3', maxTicksLimit: 8, font: { size: 10 } },
        grid: { color: '#2d3f56' },
      },
      y: {
        ticks: { color: '#8b9cb3', font: { size: 10 } },
        grid: { color: '#2d3f56' },
      },
    },
  };

  const doughnutOptions = {
    responsive: true,
    plugins: {
      legend: {
        position: 'right' as const,
        labels: { color: '#8b9cb3', font: { size: 11 } },
      },
    },
  };

  if (loading) {
    return <div className="loading">Loading grid data…</div>;
  }

  const dataAvailable = reading != null;

  return (
    <div className="dashboard">
      <header className="header">
        <div>
          <h1>Irish Grid Monitor</h1>
          <p className="subtitle">Republic of Ireland · EirGrid live data</p>
        </div>
        {lastUpdated && (
          <span className="updated">Updated {lastUpdated.toLocaleTimeString('en-IE')}</span>
        )}
      </header>

      {error && <div className="error-banner">{error}</div>}

      {!dataAvailable && (
        <div className="empty-state">
          Waiting for first data poll — this can take up to 5 minutes after startup.
        </div>
      )}

      <section className="metrics-grid">
        <MetricCard
          label="Current Demand"
          value={formatMw(reading?.demandMw)}
          unit="MW"
        />
        <MetricCard
          label="Renewable"
          value={formatPercent(reading?.renewablePercentage)}
          unit="%"
        />
        <MetricCard
          label="Peak Demand (Today)"
          value={formatMw(analytics?.peakDemandMw)}
          unit="MW"
        />
        <MetricCard
          label="Rolling Avg Demand"
          value={formatMw(analytics?.rollingAverageDemandMw)}
          unit="MW"
        />
      </section>

      <section className="charts-row">
        <div className="chart-card">
          <h2>Demand Trend (24h)</h2>
          {readings.length > 0 ? (
            <Line data={demandChartData} options={chartOptions} />
          ) : (
            <div className="empty-state">No readings yet</div>
          )}
        </div>
        <div className="chart-card">
          <h2>Renewable % (24h)</h2>
          {readings.length > 0 ? (
            <Line data={renewableChartData} options={chartOptions} />
          ) : (
            <div className="empty-state">No readings yet</div>
          )}
        </div>
      </section>

      <section className="bottom-row">
        <div className="chart-card">
          <h2>Generation Mix</h2>
          {fuelLabels.length > 0 ? (
            <>
              <Doughnut data={fuelChartData} options={doughnutOptions} />
              <p className="solar-note">Solar not reported separately by EirGrid for ROI.</p>
            </>
          ) : (
            <div className="empty-state">No fuel mix data yet</div>
          )}
        </div>
        <div className="chart-card">
          <h2>Active Alerts</h2>
          <AlertsPanel alerts={alerts} />
        </div>
      </section>
    </div>
  );
}
