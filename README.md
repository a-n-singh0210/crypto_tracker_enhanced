# CryptoVault Enhanced: AI-Powered Portfolio Tracker

A professional-grade, full-stack cryptocurrency portfolio management system featuring real-time market data, AI-driven price predictions, and high-security reporting.

---

##  New Enhanced Features

### Security & Authentication
*   **2-Factor CAPTCHA:** Alphanumeric challenge-response system on the login page to prevent automated bot attacks.
*   **Encrypted PDF Reports:** Generates professional portfolio summaries protected with **AES-128 bit encryption**. Password format: `username + last 3 digits of account password`.
*   **Zero-Trust Mutations:** Deleting or editing assets requires a secondary password verification to ensure data integrity.
*   **Secure Hashing:** All user credentials are protected using **BCrypt salting and hashing** in the SQL database.

### AI & Analytics
*   **Multi-Model Predictions:** An aggregate forecasting engine that uses 5 distinct sources:
    1.  **MA-7:** 7-day Moving Average analysis.
    2.  **Market Momentum:** Trend-based forecasting.
    3.  **DEX Flow:** Real-time volume bias from decentralized exchanges.
    4.  **Volatility Weighted:** Statistical variance analysis.
    5.  **Statistical Forecast:** Bayesian-style trend projection.
*   **Intelligent Sanitization:** Built-in "Currency Sanity Check" to detect and neutralize USD vs INR data mismatches from external APIs.
*   **Hysteresis Threshold:** A 0.5% volatility filter to reduce noise and provide more reliable BUY/SELL/HOLD recommendations.

### 🌐 Real-Time Data & Failover
*   **Multi-Source API:** Integrates CoinGecko, Coinlore, DexScreener, and CoinPaprika.
*   **Resilient Fallback:** Automatically switches data sources if primary APIs reach rate limits (429 errors).

---

## 🛠️ Technology Stack
*   **Backend:** Spring Boot (Java 17), Spring Security, Hibernate/JPA.
*   **Frontend:** React 18, Tailwind-style Vanilla CSS, Lucide Icons.
*   **Database:** MySQL / TiDB.
*   **Security:** Bouncy Castle (Encryption), BCrypt (Hashing).
*   **Reporting:** OpenPDF (LibrePDF).

---

## 🚀 Getting Started

### 1. Database Setup
Create a MySQL database named `crypto_tracker`:
```sql
CREATE DATABASE crypto_tracker;
```

### 2. Configuration
Update `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/crypto_tracker
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 3. Execution
**Run Backend:**
```bash
./mvnw spring-boot:run
```

**Run Frontend:**
```bash
cd frontend
npm install
npm start
```

---

## 🛠️ Project Structure
*   `PdfReportService.java`: Core logic for encrypted report generation.
*   `PredictionService.java`: The multi-model AI forecasting engine.
*   `PriceService.java`: Multi-source API consumer with failover logic.
*   `Login.js`: Enhanced security UI with 2-Factor CAPTCHA.
