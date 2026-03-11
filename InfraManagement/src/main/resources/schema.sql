-- Create Database
CREATE DATABASE IF NOT EXISTS infra_management;
USE infra_management;

-- Provider Table
CREATE TABLE IF NOT EXISTS providers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) UNIQUE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Subscription Table
CREATE TABLE IF NOT EXISTS subscriptions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    provider_id BIGINT NOT NULL,
    subscription_name VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL,
    monthly_cost DECIMAL(12,2) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (provider_id) REFERENCES providers(id) ON DELETE CASCADE
);

-- Usage Records Table
CREATE TABLE IF NOT EXISTS usage_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    subscription_id BIGINT NOT NULL,
    usage_units DOUBLE NOT NULL,
    usage_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (subscription_id) REFERENCES subscriptions(id) ON DELETE CASCADE
);

-- Cost Records Table
CREATE TABLE IF NOT EXISTS cost_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    subscription_id BIGINT NOT NULL,
    cost_amount DECIMAL(12,2) NOT NULL,
    billing_date DATE NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (subscription_id) REFERENCES subscriptions(id) ON DELETE CASCADE
);

-- Create Indexes for Performance
CREATE INDEX idx_subscription_provider ON subscriptions(provider_id);
CREATE INDEX idx_usage_subscription ON usage_records(subscription_id);
CREATE INDEX idx_usage_date ON usage_records(usage_date);
CREATE INDEX idx_cost_subscription ON cost_records(subscription_id);
CREATE INDEX idx_cost_date ON cost_records(billing_date);
CREATE INDEX idx_subscription_status ON subscriptions(status);
CREATE INDEX idx_subscription_start_date ON subscriptions(start_date);

-- Insert Sample Data
INSERT IGNORE INTO providers (id, name) VALUES
(1, 'AWS'),
(2, 'AZURE'),
(3, 'GCP');

INSERT IGNORE INTO subscriptions (id, provider_id, subscription_name, status, monthly_cost, start_date, end_date) VALUES
(1, 1, 'AWS-Compute-Production', 'ACTIVE', 5000.00, '2024-01-15', NULL),
(2, 1, 'AWS-Storage-Backup', 'ACTIVE', 1200.00, '2024-02-01', NULL),
(3, 2, 'Azure-VMs', 'ACTIVE', 3500.00, '2023-12-20', NULL),
(4, 2, 'Azure-Database', 'PAUSED', 2000.00, '2024-01-10', NULL),
(5, 3, 'GCP-BigQuery', 'ACTIVE', 1500.00, '2024-03-01', NULL),
(6, 1, 'AWS-CDN', 'CANCELLED', 800.00, '2023-06-15', '2024-02-28');
