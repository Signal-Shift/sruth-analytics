CREATE TABLE energy_readings (
    id UUID PRIMARY KEY,
    timestamp TIMESTAMPTZ NOT NULL,
    region VARCHAR(10) NOT NULL,
    demand_mw NUMERIC(10, 2),
    wind_generation_mw NUMERIC(10, 2),
    solar_generation_mw NUMERIC(10, 2),
    total_generation_mw NUMERIC(10, 2),
    renewable_percentage NUMERIC(5, 2),
    fuel_mix JSONB,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_energy_readings_timestamp ON energy_readings (timestamp DESC);
CREATE INDEX idx_energy_readings_region_timestamp ON energy_readings (region, timestamp DESC);

CREATE TABLE energy_analytics (
    id UUID PRIMARY KEY,
    timestamp TIMESTAMPTZ NOT NULL,
    region VARCHAR(10) NOT NULL,
    daily_average_demand_mw NUMERIC(10, 2),
    peak_demand_mw NUMERIC(10, 2),
    rolling_average_demand_mw NUMERIC(10, 2),
    renewable_percentage NUMERIC(5, 2),
    reading_count INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_energy_analytics_timestamp ON energy_analytics (timestamp DESC);
CREATE INDEX idx_energy_analytics_region_timestamp ON energy_analytics (region, timestamp DESC);

CREATE TABLE energy_alerts (
    id UUID PRIMARY KEY,
    timestamp TIMESTAMPTZ NOT NULL,
    region VARCHAR(10) NOT NULL,
    type VARCHAR(30) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    message TEXT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    resolved_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_energy_alerts_active ON energy_alerts (active, timestamp DESC);
CREATE INDEX idx_energy_alerts_region_type ON energy_alerts (region, type, active);
