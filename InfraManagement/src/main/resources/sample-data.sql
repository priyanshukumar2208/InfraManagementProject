-- Sample Data for Testing Analytics API

-- Insert sample usage records for AWS subscription
INSERT INTO usage_records (subscription_id, usage_units, usage_date) VALUES
(1, 100.5, '2024-02-01'),
(1, 105.2, '2024-02-02'),
(1, 98.3, '2024-02-03'),
(1, 110.1, '2024-02-04'),
(1, 102.8, '2024-02-05'),
(1, 115.5, '2024-02-06'),
(1, 108.9, '2024-02-07'),
(1, 120.3, '2024-02-08'),
(1, 112.4, '2024-02-09'),
(1, 118.7, '2024-02-10'),
(1, 125.2, '2024-02-11'),
(1, 132.1, '2024-02-12'),
(1, 128.5, '2024-02-13'),
(1, 135.3, '2024-02-14'),
(1, 142.8, '2024-02-15');

-- Insert sample usage records for Storage subscription
INSERT INTO usage_records (subscription_id, usage_units, usage_date) VALUES
(2, 50.2, '2024-02-01'),
(2, 52.1, '2024-02-02'),
(2, 48.3, '2024-02-03'),
(2, 55.4, '2024-02-04'),
(2, 51.2, '2024-02-05'),
(2, 58.9, '2024-02-06'),
(2, 54.5, '2024-02-07'),
(2, 60.2, '2024-02-08'),
(2, 56.1, '2024-02-09'),
(2, 62.3, '2024-02-10'),
(2, 59.6, '2024-02-11'),
(2, 65.1, '2024-02-12'),
(2, 61.8, '2024-02-13'),
(2, 67.4, '2024-02-14'),
(2, 71.2, '2024-02-15');

-- Insert sample usage records for Azure subscription
INSERT INTO usage_records (subscription_id, usage_units, usage_date) VALUES
(3, 75.3, '2024-02-01'),
(3, 78.2, '2024-02-02'),
(3, 72.1, '2024-02-03'),
(3, 82.5, '2024-02-04'),
(3, 76.8, '2024-02-05'),
(3, 85.2, '2024-02-06'),
(3, 80.4, '2024-02-07'),
(3, 88.6, '2024-02-08'),
(3, 84.1, '2024-02-09'),
(3, 91.3, '2024-02-10'),
(3, 89.5, '2024-02-11'),
(3, 95.2, '2024-02-12'),
(3, 92.7, '2024-02-13'),
(3, 98.1, '2024-02-14'),
(3, 105.4, '2024-02-15');

-- Insert sample usage records for GCP subscription
INSERT INTO usage_records (subscription_id, usage_units, usage_date) VALUES
(5, 60.1, '2024-02-01'),
(5, 63.4, '2024-02-02'),
(5, 58.2, '2024-02-03'),
(5, 66.8, '2024-02-04'),
(5, 62.5, '2024-02-05'),
(5, 69.3, '2024-02-06'),
(5, 65.1, '2024-02-07'),
(5, 72.4, '2024-02-08'),
(5, 70.2, '2024-02-09'),
(5, 75.8, '2024-02-10'),
(5, 73.6, '2024-02-11'),
(5, 78.9, '2024-02-12'),
(5, 76.4, '2024-02-13'),
(5, 82.1, '2024-02-14'),
(5, 88.3, '2024-02-15');

-- Insert sample cost records for AWS subscription
INSERT INTO cost_records (subscription_id, cost_amount, billing_date) VALUES
(1, 5000.00, '2024-02-01'),
(1, 5200.50, '2024-02-15');

-- Insert sample cost records for Storage subscription
INSERT INTO cost_records (subscription_id, cost_amount, billing_date) VALUES
(2, 1200.00, '2024-02-01'),
(2, 1250.75, '2024-02-15');

-- Insert sample cost records for Azure subscription
INSERT INTO cost_records (subscription_id, cost_amount, billing_date) VALUES
(3, 3500.00, '2024-02-01'),
(3, 3600.25, '2024-02-15');

-- Insert sample cost records for GCP subscription
INSERT INTO cost_records (subscription_id, cost_amount, billing_date) VALUES
(5, 1500.00, '2024-02-01'),
(5, 1550.50, '2024-02-15');

-- Add some recent data for current month (March)
INSERT INTO usage_records (subscription_id, usage_units, usage_date) VALUES
(1, 145.2, '2024-03-01'),
(1, 152.3, '2024-03-02'),
(1, 148.1, '2024-03-03'),
(2, 72.5, '2024-03-01'),
(2, 75.3, '2024-03-02'),
(2, 70.8, '2024-03-03'),
(3, 108.2, '2024-03-01'),
(3, 112.5, '2024-03-02'),
(3, 105.9, '2024-03-03'),
(5, 92.1, '2024-03-01'),
(5, 96.3, '2024-03-02'),
(5, 89.7, '2024-03-03');

INSERT INTO cost_records (subscription_id, cost_amount, billing_date) VALUES
(1, 5100.00, '2024-03-01'),
(2, 1225.50, '2024-03-01'),
(3, 3550.75, '2024-03-01'),
(5, 1525.25, '2024-03-01');

-- Verify data
SELECT COUNT(*) as total_usage_records FROM usage_records;
SELECT COUNT(*) as total_cost_records FROM cost_records;
SELECT p.name, COUNT(DISTINCT s.id) as subscription_count 
FROM providers p 
LEFT JOIN subscriptions s ON p.id = s.provider_id 
GROUP BY p.name;
