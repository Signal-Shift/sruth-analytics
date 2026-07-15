export interface Reading {
  timestamp: string;
  region: string;
  demandMw: number;
  windGenerationMw: number;
  solarGenerationMw: number;
  totalGenerationMw: number;
  renewablePercentage: number;
  fuelMix: Record<string, number>;
}

export interface Analytics {
  timestamp: string;
  region: string;
  dailyAverageDemandMw: number;
  peakDemandMw: number;
  rollingAverageDemandMw: number;
  renewablePercentage: number;
  readingCount: number;
}

export interface Alert {
  id: string;
  timestamp: string;
  region: string;
  type: 'LOW_RENEWABLE' | 'HIGH_DEMAND' | 'DEMAND_SPIKE';
  severity: 'INFO' | 'WARNING' | 'CRITICAL';
  message: string;
  active: boolean;
}

export interface CurrentStatus {
  latestReading: Reading | null;
  latestAnalytics: Analytics | null;
  dataAvailable: boolean;
}

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? '';

async function fetchJson<T>(path: string): Promise<T> {
  const response = await fetch(`${API_BASE}${path}`);
  if (!response.ok) {
    throw new Error(`API error: ${response.status} ${response.statusText}`);
  }
  if (response.status === 204) {
    return null as T;
  }
  return response.json();
}

export function fetchCurrentStatus(): Promise<CurrentStatus> {
  return fetchJson<CurrentStatus>('/api/v1/status/current');
}

export function fetchRecentReadings(hours = 24): Promise<Reading[]> {
  return fetchJson<Reading[]>(`/api/v1/readings/recent?hours=${hours}`);
}

export function fetchActiveAlerts(): Promise<Alert[]> {
  return fetchJson<Alert[]>('/api/v1/alerts/active');
}

export function fetchLatestFuelMix(): Promise<Record<string, number>> {
  return fetchJson<Record<string, number>>('/api/v1/fuel-mix/latest');
}
