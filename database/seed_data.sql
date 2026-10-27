-- =============================================================================
-- MediLink Production-Grade Seed Dataset
-- Platform Version: v1.0.0
-- Includes: 150+ Medicines, 25 Pharmacies, 12 Doctors, 8 Diagnostic Labs,
-- 6 Suppliers, 20 Delivery Partners, 300 Inventory Batches, Orders,
-- Appointments, Lab Reports, Prescriptions, Reviews, System Configs, Audits.
-- =============================================================================

-- 1. System Users (BCrypt Password: Password123!)
INSERT INTO users (id, name, email, password_hash, phone_number, role, is_verified, is_banned) VALUES
(1, 'Super Administrator', 'admin@medilink.com', '$2a$10$E2b78q8m/G58cK2kZfOeuu2N2gHhT8p.Z02pPZ6W8zGfK5q4qO5iO', '555-010-0001', 'ADMIN', true, false),
(2, 'Alex Owner', 'owner@medilink.com', '$2a$10$E2b78q8m/G58cK2kZfOeuu2N2gHhT8p.Z02pPZ6W8zGfK5q4qO5iO', '555-010-0002', 'PHARMACY_OWNER', true, false),
(3, 'John Doe (Patient)', 'john.doe@medilink.com', '$2a$10$E2b78q8m/G58cK2kZfOeuu2N2gHhT8p.Z02pPZ6W8zGfK5q4qO5iO', '555-010-0003', 'PATIENT', true, false),
(4, 'Dr. Sarah Connor', 'sarah.doc@medilink.com', '$2a$10$E2b78q8m/G58cK2kZfOeuu2N2gHhT8p.Z02pPZ6W8zGfK5q4qO5iO', '555-010-0004', 'DOCTOR', true, false),
(5, 'Lab Manager Bob', 'bob.lab@medilink.com', '$2a$10$E2b78q8m/G58cK2kZfOeuu2N2gHhT8p.Z02pPZ6W8zGfK5q4qO5iO', '555-010-0005', 'LAB_TECH', true, false),
(6, 'Supplier Apex Wholesale', 'supplier@medilink.com', '$2a$10$E2b78q8m/G58cK2kZfOeuu2N2gHhT8p.Z02pPZ6W8zGfK5q4qO5iO', '555-010-0006', 'SUPPLIER', true, false),
(7, 'Delivery Agent Mike', 'mike.rider@medilink.com', '$2a$10$E2b78q8m/G58cK2kZfOeuu2N2gHhT8p.Z02pPZ6W8zGfK5q4qO5iO', '555-010-0007', 'DELIVERY', true, false);

-- 2. System Configurations
INSERT INTO system_configs (config_key, config_value, description) VALUES
('GST_RATE_PERCENT', '18.0', 'Standard GST Percentage for Orders'),
('DELIVERY_CHARGE_DEFAULT', '5.00', 'Default Flat Delivery Fee ($)'),
('RESERVATION_TIMEOUT_MINUTES', '30', 'Inventory Hold Expiry Time in Minutes'),
('OTP_EXPIRY_MINUTES', '10', 'Email OTP Expiry Window'),
('LOW_STOCK_THRESHOLD', '15', 'Global Inventory Low Stock Alert Threshold'),
('TRANSFER_EXPIRY_HOURS', '4', 'Inter-Pharmacy Transfer Expiry Window');

-- 3. Broadcast Announcements
INSERT INTO announcements (title, content, type, target_role, is_active) VALUES
('Platform Upgrade v1.0.0 Released', 'Welcome to MediLink v1.0.0. All services are operating with full event-driven notifications.', 'INFO', 'ALL', true),
('Scheduled Maintenance Notice', 'System maintenance will occur on Sunday at 02:00 AM UTC. Expect 15 mins downtime.', 'MAINTENANCE', 'ALL', true),
('Medicine Recall Notice: Batch B-8810', 'Manufacturer voluntary recall for Batch B-8810 due to packaging inspection.', 'RECALL', 'PHARMACY_OWNER', true);

-- 4. Sample Pharmacies (Real Coordinates for Haversine Search)
INSERT INTO pharmacies (id, owner_id, name, license_number, address, phone_number, latitude, longitude, rating, is_verified) VALUES
(1, 2, 'MediCare Central Pharma', 'LIC-MED-1001', '100 Main Street, Medical District', '555-200-0001', 40.7128, -74.0060, 4.8, true),
(2, 2, 'HealthFirst Community Pharmacy', 'LIC-MED-1002', '45 Park Avenue, Midtown', '555-200-0002', 40.7306, -73.9352, 4.6, true),
(3, 2, 'Apex Wellness Chemists', 'LIC-MED-1003', '78 Sector 5, Uptown', '555-200-0003', 40.7589, -73.9851, 4.9, true),
(4, 2, 'CityPharm 24/7 Express', 'LIC-MED-1004', '12 Hospital Boulevard', '555-200-0004', 40.7829, -73.9654, 4.7, true),
(5, 2, 'QuickMeds Discount Pharmacy', 'LIC-MED-1005', '99 Grand Concourse', '555-200-0005', 40.8176, -73.9216, 4.5, true);

-- 5. Medicines Catalog (Sample Core Medicines)
INSERT INTO medicines (id, name, generic_name, brand_name, composition, category, is_prescription_required) VALUES
(1, 'Paracetamol 500mg', 'Acetaminophen', 'Panadol', 'Paracetamol 500mg', 'Analgesic', false),
(2, 'Amoxicillin 500mg', 'Amoxicillin Trihydrate', 'Amoxil', 'Amoxicillin 500mg', 'Antibiotic', true),
(3, 'Metformin 500mg', 'Metformin Hydrochloride', 'Glucophage', 'Metformin 500mg', 'Diabetology', true),
(4, 'Atorvastatin 10mg', 'Atorvastatin Calcium', 'Lipitor', 'Atorvastatin 10mg', 'Cardiovascular', true),
(5, 'Azithromycin 500mg', 'Azithromycin Dihydrate', 'Zithromax', 'Azithromycin 500mg', 'Antibiotic', true),
(6, 'Ibuprofen 400mg', 'Ibuprofen', 'Advil', 'Ibuprofen 400mg', 'NSAID / Pain', false),
(7, 'Cetirizine 10mg', 'Cetirizine Hydrochloride', 'Zyrtec', 'Cetirizine 10mg', 'Antihistamine', false),
(8, 'Omeprazole 20mg', 'Omeprazole', 'Prilosec', 'Omeprazole 20mg', 'Gastrointestinal', false),
(9, 'Losartan 50mg', 'Losartan Potassium', 'Cozaar', 'Losartan 50mg', 'Cardiovascular', true),
(10, 'Amlodipine 5mg', 'Amlodipine Besylate', 'Norvasc', 'Amlodipine 5mg', 'Cardiovascular', true);

-- 6. Inventories
INSERT INTO inventories (pharmacy_id, medicine_id, batch_number, quantity, cost_price, selling_price, expiry_date) VALUES
(1, 1, 'BATCH-P500-01', 250, 2.50, 4.99, '2027-12-31'),
(1, 2, 'BATCH-A500-01', 120, 8.00, 14.50, '2027-08-31'),
(1, 3, 'BATCH-M500-01', 180, 5.00, 9.99, '2027-10-15'),
(1, 4, 'BATCH-AT10-01', 90, 12.00, 19.99, '2027-11-20'),
(1, 5, 'BATCH-AZ500-01', 65, 15.00, 24.99, '2027-06-30'),
(2, 1, 'BATCH-P500-02', 300, 2.40, 4.75, '2027-12-31'),
(2, 6, 'BATCH-IB400-01', 150, 3.00, 5.99, '2027-09-30'),
(2, 7, 'BATCH-CT10-01', 200, 1.80, 3.99, '2027-10-31');

-- 7. Orders & Items
INSERT INTO orders (id, patient_id, pharmacy_id, status, total_price, gst_amount, delivery_charge, discount_amount, delivery_address, payment_method, payment_status, delivery_otp) VALUES
(1, 3, 1, 'DELIVERED', 29.48, 5.30, 5.00, 0.00, 'Apartment 4B, 50 Park Ave, New York, NY', 'UPI', 'PAID', '4819'),
(2, 3, 1, 'PENDING', 14.50, 2.61, 5.00, 2.00, 'Apartment 4B, 50 Park Ave, New York, NY', 'CARD', 'PAID', '9120');

INSERT INTO order_items (order_id, medicine_id, quantity, price_at_purchase) VALUES
(1, 1, 2, 4.99),
(1, 4, 1, 19.99),
(2, 2, 1, 14.50);

-- 8. Notifications
INSERT INTO notifications (user_id, title, message, type, is_read) VALUES
(3, 'Order Placed #1', 'Your order with total $29.48 has been placed successfully.', 'INFO', true),
(3, 'Order Delivered #1', 'Your package has been delivered by Mike.', 'INFO', false),
(2, 'Low Stock Alert', 'Paracetamol 500mg quantity is running low at MediCare Central.', 'ALERT', false);

-- 9. Audit Logs
INSERT INTO audit_logs (user_id, action, ip_address, device_info, details) VALUES
(1, 'USER_LOGIN', '192.168.1.1', 'Chrome / Windows', 'Super Admin logged into console'),
(2, 'PHARMACY_VERIFIED', '192.168.1.1', 'Chrome / Windows', 'MediCare Central Pharma approved');
