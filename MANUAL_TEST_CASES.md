# 🧪 Helios — Manual Test Case Specification Document

This document provides a formal, reproducible verification matrix for the **Helios Solar Energy Monitoring System**. It covers Authentication, Role-Based Access Control (RBAC), Smart Energy Planner, Sustainability Dashboard, Tariff Management, Device Maintenance Center, Form Validations, and Responsive Viewports.

---

## 1. Authentication & Session Management

| TC ID | Test Scenario | Steps | Expected Result | Status |
|---|---|---|---|---|
| **AUTH-01** | Admin Authentication | Navigate to `/login`, enter `admin@solar.local` / `admin123`, submit | Redirects to `/admin/dashboard`. Navigation sidebar shows Operations options. Session is initialized. | PASS |
| **AUTH-02** | Homeowner Authentication | Navigate to `/login`, enter `alice@solar.local` / `user123`, submit | Redirects to `/homeowner/dashboard`. Navigation shows Energy Management items. Alice's solar fleet and battery gauge load. | PASS |
| **AUTH-03** | Invalid Password Rejection | Enter `alice@solar.local` with wrong password `wrongpass` | Returns to `/login` with flash error: *"Invalid email or password."* Session is not created. | PASS |
| **AUTH-04** | Session Termination (Logout) | Click "Sign Out" from sidebar footer or visit `/logout` | Session is invalidated, cookies cleared, redirects to `/login`. Back button cannot access protected views. | PASS |

---

## 2. Role-Based Access Control (RBAC)

| TC ID | Test Scenario | Steps | Expected Result | Status |
|---|---|---|---|---|
| **RBAC-01** | Homeowner Accessing Admin Routes | Log in as `alice@solar.local` (Homeowner), navigate directly to `/admin/tariffs` or `/admin/maintenance` | Denied by `RoleFilter`. Redirects to `/homeowner/dashboard` with flash error: *"Access Denied: Administrative privileges required."* | PASS |
| **RBAC-02** | Unauthenticated Deep Linking | Log out, attempt to access `/homeowner/savings` or `/admin/devices` | Intercepted by `AuthFilter`. Redirects to `/login`. Upon authentication, redirects to original destination. | PASS |

---

## 3. Smart Energy Planner

| TC ID | Test Scenario | Steps | Expected Result | Status |
|---|---|---|---|---|
| **PLAN-01** | Homeowner Planner Dashboard Widget | Log in as `alice@solar.local`, view `/homeowner/dashboard` | Displays "Smart Energy Planner Advice" card with top actionable recommendations, priority chips (`HIGH`/`MEDIUM`), reason, and estimated savings badge. | PASS |
| **PLAN-02** | Full Recommendations Page | Click "View All &rarr;" or navigate to `/homeowner/recommendations` | Loads all rule recommendations. Shows active grid rate banner, filter pills (All, New, Viewed, Dismissed), and detailed explanations. | PASS |
| **PLAN-03** | Filter Recommendations | Click "New" or "Dismissed" filter pill | URL updates with `?filter=NEW`. List filters dynamically to matching status. | PASS |
| **PLAN-04** | Dismiss Single Recommendation | Click the "Dismiss" (&times;) icon on any recommendation card | Submits `action=dismiss`. Recommendation transitions to `DISMISSED` state with timestamp; flash message confirms dismissal. | PASS |
| **PLAN-05** | Dismiss All Recommendations | Click "Dismiss All" button and confirm prompt | Submits `action=dismissAll`. All active cards for homeowner are marked `DISMISSED`. | PASS |

---

## 4. Cost, Savings & Sustainability Dashboard

| TC ID | Test Scenario | Steps | Expected Result | Status |
|---|---|---|---|---|
| **SUST-01** | 7-Day & 30-Day Scorecard Metrics | Navigate to `/homeowner/savings` | 4 summary cards display: Estimated Solar Generated, Grid Consumed, Financial Savings, and CO2 Avoided (with trees planted equivalent). Values are clearly marked as estimated. | PASS |
| **SUST-02** | Timeframe Filtering (7d vs 30d) | Click "Last 30 Days" button | Page refreshes with `period=30d`. Scorecard aggregates 30-day totals. Bar chart and savings line chart update accordingly. | PASS |
| **SUST-03** | Custom Date Range Filtering | Click "Custom Range", select start and end dates, click "Apply Filter" | Validates range; updates table and charts with daily records strictly within the chosen window. | PASS |
| **SUST-04** | Daily Historical Ledger | Inspect the table at `/homeowner/savings` | Each day shows Solar Harvest (kWh), Grid Import (kWh), Self-Consumption %, Grid Cost ($), Savings ($), and CO2 Avoided (kg). | PASS |

---

## 5. Tariff Governance

| TC ID | Test Scenario | Steps | Expected Result | Status |
|---|---|---|---|---|
| **TAR-01** | Admin View Active Schedule | Log in as `admin@solar.local`, navigate to `/admin/tariffs` | Displays current active tariff banner (e.g. Standard Daytime Solar, Peak Evening Demand) with rate and time bounds. | PASS |
| **TAR-02** | Create New Tariff Period | Click "+ Add Tariff Period", enter Name: `Summer Critical Peak`, Category: `PEAK`, Start: `15:00`, End: `19:00`, Rate: `0.4850`, Submit | Validates inputs; inserts new tariff into `tariff_periods`; flash success message displayed; appears in table. | PASS |
| **TAR-03** | Toggle Tariff Active State | Click "Deactivate" / "Activate" button on a tariff row | Submits `action=toggle`. Status toggles between `ACTIVE` and `INACTIVE` immediately. | PASS |
| **TAR-04** | Rate Validation | Enter negative rate (`-0.10`) or zero | Client HTML5 `min="0.0001"` and server `ValidationUtil.validateTariffRate` reject submission with error message. | PASS |

---

## 6. Device Maintenance Center

| TC ID | Test Scenario | Steps | Expected Result | Status |
|---|---|---|---|---|
| **MAINT-01** | Maintenance Dashboard Overview | Navigate to `/admin/maintenance` | Shows KPI counts for Active/Open issues, fleet size, and service history. Displays tickets list with severity badges. | PASS |
| **MAINT-02** | Log New Maintenance Ticket | Click "+ Log Maintenance Ticket", select target device, enter Code: `TCK-2026-004`, Title: `Inverter High Temp Alarm`, Severity: `HIGH`, Assignee: `Elena Rostova`, Submit | Creates ticket in `maintenance_tickets`; status defaults to `OPEN`; appears at the top of work orders. | PASS |
| **MAINT-03** | Transition Ticket Workflow | In tickets table, change status dropdown from `OPEN` to `IN_PROGRESS` or `RESOLVED` | Auto-submits `action=updateStatus`; updates database; sets `resolved_at` timestamp if resolved. | PASS |
| **MAINT-04** | Device Diagnostics & Health Score | Click "Inspect" or visit `/admin/devices/detail?id=1` | Displays 0-100% Health Score gauge (Optimal/Good/Degraded/Critical), breakdown of status/alert/telemetry points, active alerts, recent readings, and service timeline. | PASS |
| **MAINT-05** | Service Event Timeline | Inspect timeline on device detail view | Chronological stream merging past maintenance work orders, resolutions, and critical sensor alerts. | PASS |

---

## 7. Form Validations (Client & Server Side)

| TC ID | Test Scenario | Steps | Expected Result | Status |
|---|---|---|---|---|
| **VAL-01** | Missing Required Fields | Submit "+ Add Tariff Period" with blank name | Blocked by browser `required` attribute. If bypassed, server throws `ValidationException: Tariff Name is required`. | PASS |
| **VAL-02** | Invalid Device Code | Register device with code `D!` | Server `ValidationUtil.validateDeviceCode` throws validation error. | PASS |
| **VAL-03** | Duplicate Ticket Code | Attempt to create ticket with code `TCK-2026-001` (already exists) | Server checks uniqueness and returns error: *"Ticket code 'TCK-2026-001' is already in use."* | PASS |

---

## 8. Viewport Responsiveness Verification

| Device Type | Viewport Width | Elements Verified | Result |
|---|---|---|---|
| **Mobile Phone** | `360px` | Topbar wraps cleanly; sidebar collapses into mobile drawer; KPI cards stack to 1 column; charts scale to 100% width; tables scroll horizontally (`.table-responsive`). | PASS |
| **Tablet** | `768px` | `grid-2` layout renders cleanly; recommendation cards wrap badges and actions; gauge retains circular proportions. | PASS |
| **Desktop** | `1440px` | Full 4-column KPI grid; dual-pane comparison charts; persistent sidebar navigation; smooth glassmorphic card hover transitions. | PASS |
