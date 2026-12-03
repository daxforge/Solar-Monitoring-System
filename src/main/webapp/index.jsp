<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Helios | Real-Time Solar Energy Monitoring</title>
    <meta name="description" content="Monitor solar generation, home consumption, battery health, and grid costs from one clear, real-time dashboard.">

    <script>
        (function () {
            try {
                if (localStorage.getItem('solar_theme') === 'dark') {
                    document.documentElement.setAttribute('data-theme', 'dark');
                }
            } catch (e) {}
        })();
    </script>

    <!-- Typography -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=Plus+Jakarta+Sans:wght@500;600;700;800&display=swap" rel="stylesheet">

    <!-- Design System & Landing Styles -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/theme.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/base.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/components.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/landing.css">
</head>
<body id="top">
    <a href="#main-content" class="skip-link">Skip to main content</a>

    <!-- Top Navigation Header -->
    <header class="landing-header">
        <div class="landing-container landing-header-inner">
            <a href="#top" class="brand-link" aria-label="Helios home">
                <span class="brand-mark" aria-hidden="true">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                        <circle cx="12" cy="12" r="4.5"></circle>
                        <line x1="12" y1="2" x2="12" y2="4.5"></line>
                        <line x1="12" y1="19.5" x2="12" y2="22"></line>
                        <line x1="4.93" y1="4.93" x2="6.7" y2="6.7"></line>
                        <line x1="17.3" y1="17.3" x2="19.07" y2="19.07"></line>
                        <line x1="2" y1="12" x2="4.5" y2="12"></line>
                        <line x1="19.5" y1="12" x2="22" y2="12"></line>
                        <line x1="4.93" y1="19.07" x2="6.7" y2="17.3"></line>
                        <line x1="17.3" y1="6.7" x2="19.07" y2="4.93"></line>
                    </svg>
                </span>
                <span class="brand-wordmark">
                    <span class="brand-name">HELIOS</span>
                    <span class="brand-tagline">Solar Intelligence</span>
                </span>
            </a>

            <nav class="landing-nav" aria-label="Primary navigation">
                <a href="#product">Product</a>
                <a href="#how-it-works">How It Works</a>
                <a href="#features">Features</a>
                <a href="#security">Security</a>
            </nav>

            <div class="header-actions">
                <button type="button"
                        class="btn btn-secondary btn-icon theme-toggle-btn"
                        aria-label="Toggle color theme"
                        aria-pressed="false"
                        title="Toggle light or dark theme">
                    <svg class="theme-icon-moon" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"></path>
                    </svg>
                    <svg class="theme-icon-sun" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                        <circle cx="12" cy="12" r="4"></circle>
                        <line x1="12" y1="2" x2="12" y2="4"></line>
                        <line x1="12" y1="20" x2="12" y2="22"></line>
                        <line x1="4.93" y1="4.93" x2="6.34" y2="6.34"></line>
                        <line x1="17.66" y1="17.66" x2="19.07" y2="19.07"></line>
                        <line x1="2" y1="12" x2="4" y2="12"></line>
                        <line x1="20" y1="12" x2="22" y2="12"></line>
                        <line x1="4.93" y1="19.07" x2="6.34" y2="17.66"></line>
                        <line x1="17.66" y1="6.34" x2="19.07" y2="4.93"></line>
                    </svg>
                </button>

                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary header-cta">
                    Launch Portal
                </a>

                <button type="button"
                        id="mobileMenuBtn"
                        class="btn btn-secondary btn-icon mobile-menu-btn"
                        aria-label="Open navigation menu"
                        aria-expanded="false"
                        aria-controls="mobileNavPanel">
                    <svg class="icon-menu-open" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true">
                        <line x1="4" y1="7" x2="20" y2="7"></line>
                        <line x1="4" y1="12" x2="20" y2="12"></line>
                        <line x1="4" y1="17" x2="20" y2="17"></line>
                    </svg>
                    <svg class="icon-menu-close" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" aria-hidden="true">
                        <line x1="18" y1="6" x2="6" y2="18"></line>
                        <line x1="6" y1="6" x2="18" y2="18"></line>
                    </svg>
                </button>
            </div>
        </div>

        <!-- Compact Accessible Mobile Navigation -->
        <nav id="mobileNavPanel" class="mobile-nav-panel" aria-label="Mobile navigation" hidden>
            <div class="mobile-nav-list">
                <a href="#product">Product</a>
                <a href="#how-it-works">How It Works</a>
                <a href="#features">Features</a>
                <a href="#security">Security</a>
            </div>
            <a href="${pageContext.request.contextPath}/login" class="btn btn-primary mobile-nav-cta">
                Launch Portal
            </a>
        </nav>
    </header>

    <main id="main-content">
        <!-- Hero Section -->
        <section id="product" class="hero-section" aria-labelledby="hero-heading">
            <canvas id="heroParticleCanvas" class="hero-canvas" aria-hidden="true"></canvas>

            <div class="landing-container hero-grid">
                <div class="hero-copy fade-in">
                    <div class="hero-eyebrow">
                        <span class="hero-eyebrow-dot" aria-hidden="true"></span>
                        REAL-TIME SOLAR INTELLIGENCE
                    </div>

                    <h1 id="hero-heading" class="hero-title">
                        See every watt. Make every <span class="hero-title-accent">solar hour</span> count.
                    </h1>

                    <p class="hero-description">
                        Monitor solar generation, home consumption, battery health, and grid costs from one clear, real-time dashboard.
                    </p>

                    <div class="hero-cta-row">
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-lg">
                            Open Monitoring Console
                        </a>
                        <a href="#features" class="btn btn-secondary btn-lg">
                            Explore the Platform
                        </a>
                    </div>

                    <div class="hero-highlights" aria-label="Platform highlights">
                        <span class="hero-highlight-item">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                <polyline points="20 6 9 17 4 12"></polyline>
                            </svg>
                            Live solar &amp; home load
                        </span>
                        <span class="hero-highlight-item">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                <polyline points="20 6 9 17 4 12"></polyline>
                            </svg>
                            Battery backup visibility
                        </span>
                        <span class="hero-highlight-item">
                            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                <polyline points="20 6 9 17 4 12"></polyline>
                            </svg>
                            Threshold &amp; tariff alerts
                        </span>
                    </div>
                </div>

                <!-- Dashboard Preview Panel -->
                <aside class="dashboard-preview fade-in" aria-label="Illustrative Helios monitoring console preview">
                    <div class="preview-topbar">
                        <div class="preview-title-group">
                            <span class="preview-status-indicator" aria-hidden="true"></span>
                            <span class="preview-window-title">Helios Home Energy Overview</span>
                        </div>
                        <span class="illustrative-badge">Illustrative preview</span>
                    </div>

                    <div class="preview-body">
                        <div class="preview-kpi-grid">
                            <!-- Solar Generation -->
                            <div class="preview-metric-card">
                                <div class="preview-metric-head">
                                    <span class="preview-metric-label">Solar Generation</span>
                                    <span class="preview-metric-icon is-amber" aria-hidden="true">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <circle cx="12" cy="12" r="4"></circle>
                                            <line x1="12" y1="2" x2="12" y2="5"></line>
                                            <line x1="12" y1="19" x2="12" y2="22"></line>
                                            <line x1="4.93" y1="4.93" x2="7.05" y2="7.05"></line>
                                            <line x1="16.95" y1="16.95" x2="19.07" y2="19.07"></line>
                                        </svg>
                                    </span>
                                </div>
                                <div class="preview-metric-value">4.8 kW</div>
                                <div class="preview-metric-sub">18.4 kWh generated today</div>
                            </div>

                            <!-- Home Usage -->
                            <div class="preview-metric-card">
                                <div class="preview-metric-head">
                                    <span class="preview-metric-label">Home Usage</span>
                                    <span class="preview-metric-icon is-blue" aria-hidden="true">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <path d="M3 10.5L12 3l9 7.5"></path>
                                            <path d="M5 9.5V20h14V9.5"></path>
                                        </svg>
                                    </span>
                                </div>
                                <div class="preview-metric-value">2.1 kW</div>
                                <div class="preview-metric-sub">Powered 100% by solar</div>
                            </div>

                            <!-- Battery Health -->
                            <div class="preview-metric-card">
                                <div class="preview-metric-head">
                                    <span class="preview-metric-label">Battery Health</span>
                                    <span class="preview-metric-icon is-amber" aria-hidden="true">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <rect x="2" y="7" width="18" height="10" rx="2"></rect>
                                            <line x1="22" y1="10" x2="22" y2="14"></line>
                                        </svg>
                                    </span>
                                </div>
                                <div class="preview-battery-row">
                                    <svg class="preview-ring" viewBox="0 0 48 48" role="img" aria-label="Battery charge 84 percent">
                                        <circle class="preview-ring-track" cx="24" cy="24" r="19"></circle>
                                        <circle class="preview-ring-fill" cx="24" cy="24" r="19"
                                                stroke-dasharray="119.38" stroke-dashoffset="19.1"></circle>
                                    </svg>
                                    <div>
                                        <div class="preview-metric-value">84%</div>
                                        <div class="preview-metric-sub">Optimal &bull; ~11h backup</div>
                                    </div>
                                </div>
                            </div>

                            <!-- Grid Status -->
                            <div class="preview-metric-card">
                                <div class="preview-metric-head">
                                    <span class="preview-metric-label">Grid Status</span>
                                    <span class="preview-metric-icon is-emerald" aria-hidden="true">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                                            <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline>
                                        </svg>
                                    </span>
                                </div>
                                <div class="preview-metric-value">Exporting</div>
                                <div class="preview-metric-sub">2.7 kW net export &bull; Standard tier</div>
                            </div>
                        </div>

                        <!-- Daily Energy Flow SVG Chart -->
                        <div class="preview-chart-card">
                            <div class="preview-chart-header">
                                <span class="preview-chart-title">Daytime Generation vs. Home Usage</span>
                                <div class="preview-legend" aria-hidden="true">
                                    <span class="legend-item">
                                        <span class="legend-swatch is-solar"></span>
                                        Solar
                                    </span>
                                    <span class="legend-item">
                                        <span class="legend-swatch is-usage"></span>
                                        Usage
                                    </span>
                                </div>
                            </div>

                            <svg class="preview-svg-chart" viewBox="0 0 460 132" role="img" aria-label="Illustrative solar generation peaking midday above steady home usage">
                                <defs>
                                    <linearGradient id="solarAreaFill" x1="0" y1="0" x2="0" y2="1">
                                        <stop offset="0%" stop-color="#d97706" stop-opacity="0.22"></stop>
                                        <stop offset="100%" stop-color="#d97706" stop-opacity="0.01"></stop>
                                    </linearGradient>
                                </defs>
                                <!-- Subtle horizontal guides -->
                                <line x1="16" y1="24" x2="444" y2="24" stroke="currentColor" stroke-opacity="0.1" stroke-dasharray="3 3"></line>
                                <line x1="16" y1="62" x2="444" y2="62" stroke="currentColor" stroke-opacity="0.1" stroke-dasharray="3 3"></line>
                                <line x1="16" y1="100" x2="444" y2="100" stroke="currentColor" stroke-opacity="0.14"></line>

                                <!-- Solar curve area & line -->
                                <path d="M16 98 C72 95, 118 76, 168 42 C212 14, 256 14, 304 40 C354 68, 396 92, 444 98 L444 100 L16 100 Z"
                                      fill="url(#solarAreaFill)"></path>
                                <path d="M16 98 C72 95, 118 76, 168 42 C212 14, 256 14, 304 40 C354 68, 396 92, 444 98"
                                      fill="none" stroke="#d97706" stroke-width="2.5" stroke-linecap="round"></path>

                                <!-- Home usage line -->
                                <path d="M16 84 C74 82, 122 72, 174 75 C224 78, 272 68, 326 64 C372 60, 412 68, 444 74"
                                      fill="none" stroke="#2563eb" stroke-width="2.2" stroke-linecap="round" stroke-dasharray="5 3"></path>

                                <!-- Time axis labels -->
                                <text x="16" y="120" fill="currentColor" fill-opacity="0.6" font-size="11" font-family="Inter, sans-serif">06:00</text>
                                <text x="150" y="120" fill="currentColor" fill-opacity="0.6" font-size="11" font-family="Inter, sans-serif">10:00</text>
                                <text x="278" y="120" fill="currentColor" fill-opacity="0.6" font-size="11" font-family="Inter, sans-serif">14:00</text>
                                <text x="412" y="120" fill="currentColor" fill-opacity="0.6" font-size="11" font-family="Inter, sans-serif">18:00</text>
                            </svg>
                        </div>
                    </div>

                    <div class="preview-footer">
                        <span>Illustrative sample values shown for preview</span>
                        <span>Sign in to view live system telemetry</span>
                    </div>
                </aside>
            </div>
        </section>

        <!-- One Clear Energy View (Features Section) -->
        <section id="features" class="landing-section" aria-labelledby="features-heading">
            <div class="landing-container">
                <div class="section-header">
                    <div class="section-eyebrow">ONE CLEAR ENERGY VIEW</div>
                    <h2 id="features-heading" class="section-title">Everything your energy system is trying to tell you.</h2>
                    <p class="section-subtitle">
                        From generation to storage and grid usage, Helios turns live telemetry into clear actions.
                    </p>
                </div>

                <div class="features-grid">
                    <article class="saas-card">
                        <div class="saas-card-icon is-amber" aria-hidden="true">
                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <circle cx="12" cy="12" r="4"></circle>
                                <line x1="12" y1="2" x2="12" y2="5"></line>
                                <line x1="12" y1="19" x2="12" y2="22"></line>
                                <line x1="4.93" y1="4.93" x2="7.05" y2="7.05"></line>
                                <line x1="16.95" y1="16.95" x2="19.07" y2="19.07"></line>
                                <line x1="2" y1="12" x2="5" y2="12"></line>
                                <line x1="19" y1="12" x2="22" y2="12"></line>
                            </svg>
                        </div>
                        <h3>Live Energy Flow</h3>
                        <p>See solar production, household consumption, and grid activity as they change.</p>
                        <ul class="card-meta-list">
                            <li>
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                    <polyline points="20 6 9 17 4 12"></polyline>
                                </svg>
                                Instant kW generation and load tracking
                            </li>
                            <li>
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                    <polyline points="20 6 9 17 4 12"></polyline>
                                </svg>
                                Grid import and export visibility
                            </li>
                        </ul>
                    </article>

                    <article class="saas-card">
                        <div class="saas-card-icon is-blue" aria-hidden="true">
                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <rect x="2" y="7" width="18" height="10" rx="2"></rect>
                                <line x1="22" y1="10" x2="22" y2="14"></line>
                                <line x1="7" y1="11" x2="7" y2="13"></line>
                                <line x1="11" y1="10" x2="11" y2="14"></line>
                            </svg>
                        </div>
                        <h3>Battery Health</h3>
                        <p>Track charge level, battery condition, and estimated backup time before it becomes urgent.</p>
                        <ul class="card-meta-list">
                            <li>
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                    <polyline points="20 6 9 17 4 12"></polyline>
                                </svg>
                                State of charge and condition trends
                            </li>
                            <li>
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                    <polyline points="20 6 9 17 4 12"></polyline>
                                </svg>
                                Reserve readiness for evening peaks
                            </li>
                        </ul>
                    </article>

                    <article class="saas-card">
                        <div class="saas-card-icon is-emerald" aria-hidden="true">
                            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
                                <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
                            </svg>
                        </div>
                        <h3>Smart Alerts</h3>
                        <p>Receive clear warnings for low charge, unusual demand, and thresholds that need attention.</p>
                        <ul class="card-meta-list">
                            <li>
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                    <polyline points="20 6 9 17 4 12"></polyline>
                                </svg>
                                Prioritized alerts with plain explanations
                            </li>
                            <li>
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                    <polyline points="20 6 9 17 4 12"></polyline>
                                </svg>
                                Early notice on offline devices or spikes
                            </li>
                        </ul>
                    </article>
                </div>
            </div>
        </section>

        <!-- How It Works Section -->
        <section id="how-it-works" class="landing-section landing-section-subtle" aria-labelledby="how-heading">
            <div class="landing-container">
                <div class="section-header">
                    <div class="section-eyebrow">HOW IT WORKS</div>
                    <h2 id="how-heading" class="section-title">From raw readings to calm daily control.</h2>
                    <p class="section-subtitle">
                        No complicated spreadsheets or guesswork—just three clear steps from connection to action.
                    </p>
                </div>

                <div class="steps-grid">
                    <article class="step-card">
                        <div class="step-top-row">
                            <span class="step-number">Step 01</span>
                            <span class="step-icon" aria-hidden="true">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M12 2v4"></path>
                                    <path d="M8 6h8v4a4 4 0 0 1-8 0V6z"></path>
                                    <path d="M12 14v8"></path>
                                </svg>
                            </span>
                        </div>
                        <h3>1. Connect your system</h3>
                        <p>Sign in to your Helios portal to bring solar inverters, home meters, and battery storage into one workspace.</p>
                    </article>

                    <article class="step-card">
                        <div class="step-top-row">
                            <span class="step-number">Step 02</span>
                            <span class="step-icon" aria-hidden="true">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"></polyline>
                                </svg>
                            </span>
                        </div>
                        <h3>2. Watch live energy flow</h3>
                        <p>Follow real-time generation, household usage, battery charge, and active tariff periods in a single clean view.</p>
                    </article>

                    <article class="step-card">
                        <div class="step-top-row">
                            <span class="step-number">Step 03</span>
                            <span class="step-icon" aria-hidden="true">
                                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                    <path d="M9 18h6"></path>
                                    <path d="M10 22h4"></path>
                                    <path d="M12 2a7 7 0 0 0-4 12.7c.7.5 1 1.2 1 2h6c0-.8.3-1.5 1-2A7 7 0 0 0 12 2z"></path>
                                </svg>
                            </span>
                        </div>
                        <h3>3. Act on clear insights</h3>
                        <p>Shift heavy appliances to high-sun or off-peak hours and respond to alerts before small issues grow.</p>
                    </article>
                </div>
            </div>
        </section>

        <!-- Benefits & Trust / Security Section -->
        <section id="security" class="landing-section" aria-labelledby="trust-heading">
            <div class="landing-container trust-layout">
                <div class="trust-intro">
                    <div class="section-eyebrow">BENEFITS &amp; RELIABILITY</div>
                    <h2 id="trust-heading" class="section-title">Built for clarity, not complexity.</h2>
                    <p class="section-subtitle">
                        Solar monitoring shouldn’t feel like reading a diagnostic manual. Helios keeps essential system data organized, dependable, and easy to act on.
                    </p>

                    <div class="security-callout">
                        <div class="security-callout-title">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"></path>
                            </svg>
                            Dependable access &amp; data protection
                        </div>
                        <ul class="security-list">
                            <li>
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                    <polyline points="20 6 9 17 4 12"></polyline>
                                </svg>
                                Role-separated homeowner and administrator portals
                            </li>
                            <li>
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                    <polyline points="20 6 9 17 4 12"></polyline>
                                </svg>
                                Authenticated sessions with protected account sign-in
                            </li>
                            <li>
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
                                    <polyline points="20 6 9 17 4 12"></polyline>
                                </svg>
                                Transparent distinction between live and estimated metrics
                            </li>
                        </ul>
                    </div>
                </div>

                <div class="benefits-grid">
                    <article class="benefit-tile">
                        <span class="benefit-tile-icon" aria-hidden="true">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"></path>
                                <circle cx="12" cy="12" r="3"></circle>
                            </svg>
                        </span>
                        <h3>Real-time visibility</h3>
                        <p>Know at a glance how much power your panels are producing and where your household demand is going.</p>
                    </article>

                    <article class="benefit-tile">
                        <span class="benefit-tile-icon" aria-hidden="true">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <circle cx="12" cy="12" r="10"></circle>
                                <line x1="12" y1="8" x2="12" y2="12"></line>
                                <line x1="12" y1="16" x2="12.01" y2="16"></line>
                            </svg>
                        </span>
                        <h3>Faster issue detection</h3>
                        <p>Spot inverter dropouts, unusual consumption spikes, and threshold breaches quickly with clear alerts.</p>
                    </article>

                    <article class="benefit-tile">
                        <span class="benefit-tile-icon" aria-hidden="true">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <rect x="2" y="7" width="18" height="10" rx="2"></rect>
                                <line x1="22" y1="10" x2="22" y2="14"></line>
                            </svg>
                        </span>
                        <h3>Battery confidence</h3>
                        <p>Monitor state of charge, health status, and remaining backup time so your reserve is ready when needed.</p>
                    </article>

                    <article class="benefit-tile">
                        <span class="benefit-tile-icon" aria-hidden="true">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                                <circle cx="12" cy="12" r="10"></circle>
                                <polyline points="12 6 12 12 16 14"></polyline>
                            </svg>
                        </span>
                        <h3>Simpler energy decisions</h3>
                        <p>Align daily appliance use and battery charging with solar peaks and tariff windows without manual tracking.</p>
                    </article>
                </div>
            </div>
        </section>

        <!-- Final CTA Section -->
        <section class="final-cta-section" aria-labelledby="final-cta-heading">
            <div class="landing-container">
                <div class="final-cta-card">
                    <div class="final-cta-copy">
                        <h2 id="final-cta-heading">Make confident energy decisions, every day.</h2>
                        <p>Bring generation, usage, storage, and alerts into one dependable view.</p>
                    </div>
                    <div class="final-cta-actions">
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-lg">
                            Launch Portal
                        </a>
                        <a href="#features" class="btn btn-secondary btn-lg">
                            Explore Features
                        </a>
                    </div>
                </div>
            </div>
        </section>
    </main>

    <!-- Full SaaS Footer -->
    <footer class="landing-footer" aria-label="Site footer">
        <div class="landing-container">
            <div class="footer-top-grid">
                <div class="footer-brand">
                    <a href="#top" class="brand-link" aria-label="Helios home">
                        <span class="brand-mark" aria-hidden="true">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                                <circle cx="12" cy="12" r="4.5"></circle>
                                <line x1="12" y1="2" x2="12" y2="4.5"></line>
                                <line x1="12" y1="19.5" x2="12" y2="22"></line>
                                <line x1="4.93" y1="4.93" x2="6.7" y2="6.7"></line>
                                <line x1="17.3" y1="17.3" x2="19.07" y2="19.07"></line>
                                <line x1="2" y1="12" x2="4.5" y2="12"></line>
                                <line x1="19.5" y1="12" x2="22" y2="12"></line>
                            </svg>
                        </span>
                        <span class="brand-wordmark">
                            <span class="brand-name">HELIOS</span>
                        </span>
                    </a>
                    <p>Helios gives solar owners a clearer, real-time view of their energy system.</p>
                </div>

                <div>
                    <div class="footer-col-title">Product</div>
                    <ul class="footer-links">
                        <li><a href="#top">Overview</a></li>
                        <li><a href="#features">Features</a></li>
                        <li><a href="${pageContext.request.contextPath}/login">Monitoring Console</a></li>
                    </ul>
                </div>

                <div>
                    <div class="footer-col-title">Platform</div>
                    <ul class="footer-links">
                        <li><a href="#features">Battery Health</a></li>
                        <li><a href="#features">Alerts</a></li>
                        <li><a href="#security">Security</a></li>
                    </ul>
                </div>

                <div>
                    <div class="footer-col-title">Resources</div>
                    <ul class="footer-links">
                        <li><button type="button" class="footer-link-btn" data-modal-target="helpModal">Help Centre</button></li>
                        <li><button type="button" class="footer-link-btn" data-modal-target="statusModal">System Status</button></li>
                        <li><button type="button" class="footer-link-btn" data-modal-target="docsModal">Documentation</button></li>
                    </ul>
                </div>

                <div>
                    <div class="footer-col-title">Company</div>
                    <ul class="footer-links">
                        <li><button type="button" class="footer-link-btn" data-modal-target="aboutModal">About Helios</button></li>
                        <li><button type="button" class="footer-link-btn" data-modal-target="contactModal">Contact</button></li>
                    </ul>
                </div>
            </div>

            <div class="footer-bottom-row">
                <span>&copy; <%= java.time.Year.now().getValue() %> Helios. All rights reserved.</span>
                <div class="footer-legal-links">
                    <button type="button" class="footer-link-btn" data-modal-target="privacyModal">Privacy Policy</button>
                    <button type="button" class="footer-link-btn" data-modal-target="termsModal">Terms of Use</button>
                </div>
            </div>
        </div>
    </footer>

    <!-- Discreet Info Modals for Footer Links -->
    <div id="helpModal" class="modal-overlay" role="dialog" aria-modal="true" aria-labelledby="helpModalTitle">
        <div class="modal-window">
            <div class="modal-header">
                <h2 id="helpModalTitle" class="modal-title">Help Centre</h2>
                <button type="button" class="close-btn" data-modal-close aria-label="Close Help Centre dialog">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                        <line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line>
                    </svg>
                </button>
            </div>
            <div class="modal-body">
                <p>Sign in via the Monitoring Console to view real-time solar generation, household consumption, battery state of charge, and active alerts for your assigned property.</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary btn-sm" data-modal-close>Close</button>
                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-sm">Launch Portal</a>
            </div>
        </div>
    </div>

    <div id="statusModal" class="modal-overlay" role="dialog" aria-modal="true" aria-labelledby="statusModalTitle">
        <div class="modal-window">
            <div class="modal-header">
                <h2 id="statusModalTitle" class="modal-title">System Status</h2>
                <button type="button" class="close-btn" data-modal-close aria-label="Close System Status dialog">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                        <line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line>
                    </svg>
                </button>
            </div>
            <div class="modal-body">
                <p>Portal login, telemetry ingestion, alert evaluation, and storage monitoring services are available through this Helios instance.</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary btn-sm" data-modal-close>Close</button>
            </div>
        </div>
    </div>

    <div id="docsModal" class="modal-overlay" role="dialog" aria-modal="true" aria-labelledby="docsModalTitle">
        <div class="modal-window">
            <div class="modal-header">
                <h2 id="docsModalTitle" class="modal-title">Documentation</h2>
                <button type="button" class="close-btn" data-modal-close aria-label="Close Documentation dialog">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                        <line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line>
                    </svg>
                </button>
            </div>
            <div class="modal-body">
                <p>Helios provides separate Homeowner and Administrator views for energy monitoring, battery reserve tracking, time-of-use tariffs, and device maintenance workflows.</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary btn-sm" data-modal-close>Close</button>
            </div>
        </div>
    </div>

    <div id="aboutModal" class="modal-overlay" role="dialog" aria-modal="true" aria-labelledby="aboutModalTitle">
        <div class="modal-window">
            <div class="modal-header">
                <h2 id="aboutModalTitle" class="modal-title">About Helios</h2>
                <button type="button" class="close-btn" data-modal-close aria-label="Close About Helios dialog">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                        <line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line>
                    </svg>
                </button>
            </div>
            <div class="modal-body">
                <p style="margin-bottom: 0.75rem;">Helios helps solar owners and system operators monitor generation, home demand, storage reserves, and alerts from one unified web console.</p>
                <p style="font-size: 0.82rem; color: var(--text-muted); margin: 0;">Platform runtime: Jakarta EE 10 (Servlet 6.0, JSP 3.1), Apache Tomcat 10.1, HikariCP, and MySQL 8 / H2 JDBC.</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary btn-sm" data-modal-close>Close</button>
            </div>
        </div>
    </div>

    <div id="contactModal" class="modal-overlay" role="dialog" aria-modal="true" aria-labelledby="contactModalTitle">
        <div class="modal-window">
            <div class="modal-header">
                <h2 id="contactModalTitle" class="modal-title">Contact Helios</h2>
                <button type="button" class="close-btn" data-modal-close aria-label="Close Contact dialog">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                        <line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line>
                    </svg>
                </button>
            </div>
            <div class="modal-body">
                <p>For portal access or device support, contact your local system administrator or sign in to the Monitoring Console to log a maintenance request.</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary btn-sm" data-modal-close>Close</button>
            </div>
        </div>
    </div>

    <div id="privacyModal" class="modal-overlay" role="dialog" aria-modal="true" aria-labelledby="privacyModalTitle">
        <div class="modal-window">
            <div class="modal-header">
                <h2 id="privacyModalTitle" class="modal-title">Privacy Policy</h2>
                <button type="button" class="close-btn" data-modal-close aria-label="Close Privacy Policy dialog">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                        <line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line>
                    </svg>
                </button>
            </div>
            <div class="modal-body">
                <p>Helios stores account credentials securely and restricts device telemetry and energy summaries to authenticated sessions authorized for each property.</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary btn-sm" data-modal-close>Close</button>
            </div>
        </div>
    </div>

    <div id="termsModal" class="modal-overlay" role="dialog" aria-modal="true" aria-labelledby="termsModalTitle">
        <div class="modal-window">
            <div class="modal-header">
                <h2 id="termsModalTitle" class="modal-title">Terms of Use</h2>
                <button type="button" class="close-btn" data-modal-close aria-label="Close Terms of Use dialog">
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                        <line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line>
                    </svg>
                </button>
            </div>
            <div class="modal-body">
                <p>Use of the Helios Monitoring Console is intended for authorized solar system owners and administrators to review energy performance, battery health, and alerts.</p>
            </div>
            <div class="modal-footer">
                <button type="button" class="btn btn-secondary btn-sm" data-modal-close>Close</button>
            </div>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/assets/js/ui.js"></script>
</body>
</html>
