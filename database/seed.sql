-- ============================================================================
-- Solar Energy Monitoring System
-- Database Seed Data (Sample Dataset for Testing & Evaluation)
-- Default Passwords:
-- Admin:      admin@solar.local   / admin123
-- Homeowners: alice@solar.local   / user123
--             bob@solar.local     / user123
--             charlie@solar.local / user123
-- ============================================================================

USE solar_db;

-- 1. Insert Initial System Settings
INSERT INTO system_settings (setting_key, setting_value, updated_at) VALUES
('system_name', 'Helios Intelligent Solar Monitor', NOW()),
('tariff_per_kwh', '0.18', NOW()),
('low_battery_threshold', '20.0', NOW()),
('low_production_threshold', '30.0', NOW()),
('high_consumption_threshold', '7.5', NOW()),
('refresh_interval_sec', '5', NOW())
ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value);

-- 2. Insert Users (BCrypt hashes for 'admin123' and 'user123')
-- admin123: $2a$12$Nq9v7e8PqXbA7ZkZl8W5leF5mK2r1.L0d6Z8q5X.a8U7wK3r5pGeq
-- user123:  $2a$12$R.7w5b9Pz8a1K3l2W0v8XeF9mK5r3.L2d8Z0q7X.c0U9wK5r7pHeu
INSERT INTO users (id, name, email, password_hash, role, created_at, active) VALUES
(1, 'Administrator', 'admin@solar.local', '$2a$12$Nq9v7e8PqXbA7ZkZl8W5leF5mK2r1.L0d6Z8q5X.a8U7wK3r5pGeq', 'ADMIN', NOW(), TRUE),
(2, 'Alice Walker', 'alice@solar.local', '$2a$12$R.7w5b9Pz8a1K3l2W0v8XeF9mK5r3.L2d8Z0q7X.c0U9wK5r7pHeu', 'HOMEOWNER', NOW(), TRUE),
(3, 'Bob Jenkins', 'bob@solar.local', '$2a$12$R.7w5b9Pz8a1K3l2W0v8XeF9mK5r3.L2d8Z0q7X.c0U9wK5r7pHeu', 'HOMEOWNER', NOW(), TRUE),
(4, 'Charlie Davis', 'charlie@solar.local', '$2a$12$R.7w5b9Pz8a1K3l2W0v8XeF9mK5r3.L2d8Z0q7X.c0U9wK5r7pHeu', 'HOMEOWNER', NOW(), TRUE)
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 3. Insert 10 Devices
INSERT INTO devices (id, device_code, name, type, location, status, capacity_kw, owner_id, installed_on) VALUES
(1, 'DEV-SP-001', 'Rooftop Solar Array A', 'SOLAR_PANEL', 'Main Villa Roof, South Wing', 'ONLINE', 6.50, 2, '2023-03-15'),
(2, 'DEV-BAT-001', 'PowerVault Lithium L1', 'BATTERY', 'Garage Energy Center', 'ONLINE', 13.50, 2, '2023-03-16'),
(3, 'DEV-INV-001', 'SunnyBoy Hybrid 6.0', 'INVERTER', 'Garage Energy Center', 'ONLINE', 6.00, 2, '2023-03-16'),
(4, 'DEV-SM-001', 'SmartGrid Bi-Directional', 'SMART_METER', 'Utility Ingress Panel', 'ONLINE', 10.00, 2, '2023-03-15'),
(5, 'DEV-SP-002', 'Pergola High-Yield Solar', 'SOLAR_PANEL', 'Garden Terrace Canopy', 'ONLINE', 4.80, 3, '2023-06-10'),
(6, 'DEV-BAT-002', 'EcoPack LFP 10k', 'BATTERY', 'Basement Storage Vault', 'ONLINE', 10.00, 3, '2023-06-11'),
(7, 'DEV-INV-002', 'SolarEdge HD-Wave 5kW', 'INVERTER', 'Basement Utility Room', 'MAINTENANCE', 5.00, 3, '2023-06-11'),
(8, 'DEV-SM-002', 'Sub-panel Smart Monitor', 'SMART_METER', 'Primary Breaker Box', 'ONLINE', 8.00, 3, '2023-06-10'),
(9, 'DEV-SP-003', 'Bifacial Solar Carport', 'SOLAR_PANEL', 'West Driveway Carport', 'ONLINE', 5.20, 4, '2023-09-01'),
(10, 'DEV-SP-004', 'Auxiliary SunTracker Array', 'SOLAR_PANEL', 'East Lawn Ground Mount', 'OFFLINE', 3.50, 4, '2023-09-02')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- 4. Insert Storage Status for Battery Units
INSERT INTO storage_status (device_id, charge_percent, state, health_percent, updated_at) VALUES
(2, 78.50, 'CHARGING', 98.20, NOW()),
(6, 42.00, 'DISCHARGING', 95.80, NOW())
ON DUPLICATE KEY UPDATE charge_percent = VALUES(charge_percent), state = VALUES(state);

-- 5. Insert Sample Alerts
INSERT INTO alerts (user_id, device_id, severity, message, is_read, created_at) VALUES
(2, 2, 'INFO', 'PowerVault battery reached optimal float charge level.', TRUE, DATE_SUB(NOW(), INTERVAL 2 DAY)),
(2, 1, 'WARNING', 'Solar production dropped 35% compared to expected peak irradiance.', FALSE, DATE_SUB(NOW(), INTERVAL 4 HOUR)),
(3, 7, 'WARNING', 'Inverter scheduled maintenance cycle initiated.', FALSE, DATE_SUB(NOW(), INTERVAL 1 DAY)),
(3, 6, 'CRITICAL', 'EcoPack battery temperature exceeded 42°C threshold.', FALSE, DATE_SUB(NOW(), INTERVAL 2 HOUR)),
(4, 10, 'CRITICAL', 'Auxiliary SunTracker Array connection timed out (Device Offline).', FALSE, DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(1, 10, 'CRITICAL', 'System-wide event: Device DEV-SP-004 reported OFFLINE status.', FALSE, DATE_SUB(NOW(), INTERVAL 5 HOUR));

-- 6. Insert Historical 7-Day Energy Readings for Devices
-- Alice's Solar Panel (DEV-SP-001 / id=1)
INSERT INTO energy_readings (device_id, reading_time, production_kw, consumption_kw, battery_percent)
SELECT 1, DATE_SUB(NOW(), INTERVAL 6 DAY), 4.850, 1.200, 65.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 5 DAY), 5.200, 1.450, 72.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 4 DAY), 3.900, 1.800, 58.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 3 DAY), 5.800, 2.100, 80.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 2 DAY), 6.100, 1.600, 85.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 1 DAY), 5.400, 1.950, 75.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 12 HOUR), 4.200, 2.400, 70.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 6 HOUR), 5.750, 2.100, 78.00 UNION ALL
SELECT 1, DATE_SUB(NOW(), INTERVAL 2 HOUR), 4.900, 1.850, 79.50 UNION ALL
SELECT 1, NOW(), 4.650, 1.900, 78.50;

-- Alice's Battery (DEV-BAT-001 / id=2)
INSERT INTO energy_readings (device_id, reading_time, production_kw, consumption_kw, battery_percent)
SELECT 2, DATE_SUB(NOW(), INTERVAL 6 DAY), 0.000, 0.400, 65.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 5 DAY), 0.000, 0.500, 72.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 4 DAY), 0.000, 0.450, 58.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 3 DAY), 0.000, 0.380, 80.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 2 DAY), 0.000, 0.420, 85.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 1 DAY), 0.000, 0.400, 75.00 UNION ALL
SELECT 2, DATE_SUB(NOW(), INTERVAL 2 HOUR), 0.000, 0.350, 78.00 UNION ALL
SELECT 2, NOW(), 0.000, 0.320, 78.50;

-- Bob's Solar Panel (DEV-SP-002 / id=5)
INSERT INTO energy_readings (device_id, reading_time, production_kw, consumption_kw, battery_percent)
SELECT 5, DATE_SUB(NOW(), INTERVAL 6 DAY), 3.900, 2.100, 50.00 UNION ALL
SELECT 5, DATE_SUB(NOW(), INTERVAL 5 DAY), 4.100, 2.300, 55.00 UNION ALL
SELECT 5, DATE_SUB(NOW(), INTERVAL 4 DAY), 2.800, 2.600, 40.00 UNION ALL
SELECT 5, DATE_SUB(NOW(), INTERVAL 3 DAY), 4.400, 1.900, 60.00 UNION ALL
SELECT 5, DATE_SUB(NOW(), INTERVAL 2 DAY), 4.600, 2.200, 62.00 UNION ALL
SELECT 5, DATE_SUB(NOW(), INTERVAL 1 DAY), 3.950, 2.450, 48.00 UNION ALL
SELECT 5, NOW(), 3.800, 2.300, 42.00;

-- Charlie's Solar Panel (DEV-SP-003 / id=9)
INSERT INTO energy_readings (device_id, reading_time, production_kw, consumption_kw, battery_percent)
SELECT 9, DATE_SUB(NOW(), INTERVAL 6 DAY), 4.100, 1.500, 60.00 UNION ALL
SELECT 9, DATE_SUB(NOW(), INTERVAL 5 DAY), 4.300, 1.600, 65.00 UNION ALL
SELECT 9, DATE_SUB(NOW(), INTERVAL 4 DAY), 3.200, 1.900, 52.00 UNION ALL
SELECT 9, DATE_SUB(NOW(), INTERVAL 3 DAY), 4.700, 1.400, 70.00 UNION ALL
SELECT 9, DATE_SUB(NOW(), INTERVAL 2 DAY), 4.900, 1.700, 73.00 UNION ALL
SELECT 9, DATE_SUB(NOW(), INTERVAL 1 DAY), 4.250, 1.800, 68.00 UNION ALL
SELECT 9, NOW(), 4.150, 1.650, 66.00;

-- 7. Insert Time-of-Use (TOU) Tariff Periods
INSERT INTO tariff_periods (id, name, category, start_time, end_time, rate_per_kwh, active, created_at) VALUES
(1, 'Super Off-Peak Night', 'OFF_PEAK', '00:00:00', '06:00:00', 0.0850, TRUE, NOW()),
(2, 'Standard Daytime Solar', 'STANDARD', '06:00:00', '16:00:00', 0.1650, TRUE, NOW()),
(3, 'Peak Evening Demand', 'PEAK', '16:00:00', '21:00:00', 0.3650, TRUE, NOW()),
(4, 'Off-Peak Evening', 'OFF_PEAK', '21:00:00', '23:59:59', 0.1150, TRUE, NOW());

-- 8. Insert Actionable Recommendations for Homeowners
INSERT INTO recommendations (id, user_id, rule_key, title, reason, priority, estimated_saving, status, created_at) VALUES
(1, 2, 'SOLAR_SURPLUS', 'Solar production is high; charge the battery now', 'Rooftop Solar Array A is producing 4.8 kW with low household draw. Directing surplus to PowerVault battery now will avoid grid import during the upcoming peak window.', 'MEDIUM', 1.45, 'NEW', DATE_SUB(NOW(), INTERVAL 25 MINUTE)),
(2, 2, 'PEAK_TARIFF_APPROACH', 'Peak tariff starts soon; reduce non-essential load', 'Peak demand rate ($0.365/kWh) begins at 16:00. Pre-cooling living zones and pausing laundry cycles can maximize battery autonomy.', 'HIGH', 2.80, 'NEW', DATE_SUB(NOW(), INTERVAL 45 MINUTE)),
(3, 3, 'LOW_BATTERY_RESERVE', 'Battery reserve is below 20%; preserve stored energy', 'EcoPack LFP battery level dropped to 18%. Shift heavy inductive loads to grid baseline to avoid deep discharge degradation.', 'HIGH', 0.00, 'VIEWED', DATE_SUB(NOW(), INTERVAL 3 HOUR)),
(4, 4, 'HARDWARE_ANOMALY', 'Device DEV-SP-004 is offline; schedule maintenance', 'Auxiliary SunTracker Array has stopped reporting telemetry for over 5 hours. An inspection ticket has been flagged.', 'HIGH', 4.50, 'NEW', DATE_SUB(NOW(), INTERVAL 5 HOUR)),
(5, 2, 'OFF_PEAK_OPPORTUNITY', 'Off-peak tariff active; optimal window for high-load appliances', 'Super Off-Peak rate ($0.085/kWh) is currently active. Run EV charging and water heating before 06:00.', 'LOW', 1.90, 'DISMISSED', DATE_SUB(NOW(), INTERVAL 1 DAY));

-- 9. Insert Hardware Maintenance Tickets
INSERT INTO maintenance_tickets (id, ticket_code, device_id, title, description, severity, status, assigned_to, created_at, updated_at) VALUES
(1, 'TCK-2026-001', 10, 'Inverter String Communication Dropout', 'Array string 2 lost connectivity. Potential junction box fuse trip or RS-485 transceiver fault after severe weather.', 'CRITICAL', 'OPEN', 'Marcus Vance (Field Tech)', DATE_SUB(NOW(), INTERVAL 5 HOUR), NOW()),
(2, 'TCK-2026-002', 7, 'SolarEdge HD-Wave DC Impedance Warning', 'Inverter logged recurring DC grounding resistance fluctuations during high-temperature daytime cycles.', 'HIGH', 'IN_PROGRESS', 'Elena Rostova (Lead Engineer)', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(3, 'TCK-2026-003', 2, 'Annual Thermal Barrier & Cell Balancing Check', 'Completed scheduled battery maintenance, firmware update v4.2.1, and individual lithium cell voltage balancing.', 'LOW', 'RESOLVED', 'Dave K. (Certified Electrician)', DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 6 DAY));

-- 10. Insert 30-Day Historical Energy Summaries (Alice Walker / user_id = 2)
INSERT INTO energy_summaries (user_id, summary_date, solar_generated_kwh, grid_consumed_kwh, estimated_cost, estimated_savings, self_consumption_pct, co2_avoided_kg, created_at)
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 0 DAY), 28.500, 6.200, 1.45, 4.70, 78.25, 21.375, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 1 DAY), 31.200, 5.800, 1.35, 5.15, 81.40, 23.400, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 2 DAY), 29.800, 7.100, 1.65, 4.92, 76.18, 22.350, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 3 DAY), 34.500, 4.900, 1.15, 5.69, 85.80, 25.875, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 4 DAY), 22.400, 9.300, 2.16, 3.70, 69.50, 16.800, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 5 DAY), 33.100, 5.200, 1.21, 5.46, 84.30, 24.825, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 6 DAY), 30.600, 6.400, 1.49, 5.05, 79.08, 22.950, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 7 DAY), 27.900, 6.800, 1.58, 4.60, 75.63, 20.925, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 8 DAY), 32.000, 5.500, 1.28, 5.28, 82.81, 24.000, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 9 DAY), 26.400, 7.600, 1.77, 4.36, 71.21, 19.800, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 10 DAY), 35.800, 4.200, 0.98, 5.91, 88.27, 26.850, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 11 DAY), 24.100, 8.500, 1.98, 3.98, 64.73, 18.075, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 12 DAY), 29.500, 6.100, 1.42, 4.87, 79.32, 22.125, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 13 DAY), 33.700, 5.000, 1.17, 5.56, 85.16, 25.275, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 14 DAY), 31.000, 5.900, 1.37, 5.12, 80.97, 23.250, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 15 DAY), 28.300, 6.700, 1.56, 4.67, 76.33, 21.225, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 16 DAY), 30.100, 6.200, 1.45, 4.97, 79.40, 22.575, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 17 DAY), 25.800, 7.900, 1.84, 4.26, 69.38, 19.350, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 18 DAY), 34.200, 4.800, 1.12, 5.64, 85.96, 25.650, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 19 DAY), 29.000, 6.500, 1.51, 4.79, 77.59, 21.750, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 20 DAY), 32.400, 5.300, 1.24, 5.35, 83.64, 24.300, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 21 DAY), 27.500, 7.000, 1.63, 4.54, 74.55, 20.625, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 22 DAY), 33.900, 4.700, 1.09, 5.59, 86.14, 25.425, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 23 DAY), 23.500, 8.800, 2.05, 3.88, 62.55, 17.625, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 24 DAY), 30.800, 5.700, 1.33, 5.08, 81.49, 23.100, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 25 DAY), 35.100, 4.400, 1.03, 5.79, 87.46, 26.325, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 26 DAY), 28.700, 6.300, 1.47, 4.74, 78.05, 21.525, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 27 DAY), 31.600, 5.600, 1.31, 5.21, 82.28, 23.700, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 28 DAY), 26.900, 7.200, 1.68, 4.44, 73.23, 20.175, NOW() UNION ALL
SELECT 2, DATE_SUB(CURDATE(), INTERVAL 29 DAY), 34.000, 4.600, 1.07, 5.61, 86.47, 25.500, NOW();
