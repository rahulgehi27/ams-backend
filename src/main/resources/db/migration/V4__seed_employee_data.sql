-- V4: Seed dummy data for employees and asset_assignments

-- ── Employees (15 records: 12 active, 3 inactive) ──────────────────────

INSERT INTO employees (name, email, department, location, status, created_at) VALUES
('Rahul Sharma',     'rahul.sharma@ams.com',     'Engineering',  'Mumbai',       'ACTIVE',   NOW() - INTERVAL '180 days'),
('Priya Patel',      'priya.patel@ams.com',      'Engineering',  'Bangalore',    'ACTIVE',   NOW() - INTERVAL '170 days'),
('Amit Kumar',       'amit.kumar@ams.com',        'Design',       'Delhi',        'ACTIVE',   NOW() - INTERVAL '160 days'),
('Sneha Reddy',      'sneha.reddy@ams.com',       'Marketing',    'Hyderabad',    'ACTIVE',   NOW() - INTERVAL '150 days'),
('Vikram Singh',     'vikram.singh@ams.com',      'Engineering',  'Pune',         'ACTIVE',   NOW() - INTERVAL '140 days'),
('Ananya Gupta',     'ananya.gupta@ams.com',      'HR',           'Mumbai',       'ACTIVE',   NOW() - INTERVAL '130 days'),
('Rohan Mehta',      'rohan.mehta@ams.com',       'Finance',      'Bangalore',    'INACTIVE', NOW() - INTERVAL '120 days'),
('Deepika Nair',     'deepika.nair@ams.com',      'Engineering',  'Chennai',      'ACTIVE',   NOW() - INTERVAL '110 days'),
('Arjun Deshmukh',   'arjun.deshmukh@ams.com',   'Operations',   'Pune',         'ACTIVE',   NOW() - INTERVAL '100 days'),
('Kavita Joshi',     'kavita.joshi@ams.com',      'Marketing',    'Delhi',        'ACTIVE',   NOW() - INTERVAL '90 days'),
('Siddharth Rao',    'siddharth.rao@ams.com',     'Engineering',  'Hyderabad',    'ACTIVE',   NOW() - INTERVAL '80 days'),
('Meera Iyer',       'meera.iyer@ams.com',        'Design',       'Bangalore',    'INACTIVE', NOW() - INTERVAL '70 days'),
('Nikhil Verma',     'nikhil.verma@ams.com',      'Finance',      'Mumbai',       'ACTIVE',   NOW() - INTERVAL '60 days'),
('Pooja Agarwal',    'pooja.agarwal@ams.com',     'HR',           'Chennai',      'ACTIVE',   NOW() - INTERVAL '50 days'),
('Karan Malhotra',   'karan.malhotra@ams.com',    'Operations',   NULL,           'INACTIVE', NOW() - INTERVAL '40 days');

-- ── Asset Assignments ──────────────────────────────────────────────
-- Mix of currently assigned and historically returned assets.
-- asset_id uses a realistic format: ASSET-XXXX

-- Rahul Sharma (id=1): 2 active laptops
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, status) VALUES
(1, 'ASSET-1001', NOW() - INTERVAL '170 days', 'ASSIGNED'),
(1, 'ASSET-1002', NOW() - INTERVAL '30 days',  'ASSIGNED');

-- Priya Patel (id=2): 1 active, 1 returned
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, returned_at, status) VALUES
(2, 'ASSET-1003', NOW() - INTERVAL '160 days', NOW() - INTERVAL '60 days', 'RETURNED'),
(2, 'ASSET-1004', NOW() - INTERVAL '55 days',  NULL,                        'ASSIGNED');

-- Amit Kumar (id=3): 1 active
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, status) VALUES
(3, 'ASSET-1005', NOW() - INTERVAL '150 days', 'ASSIGNED');

-- Sneha Reddy (id=4): 2 active
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, status) VALUES
(4, 'ASSET-1006', NOW() - INTERVAL '140 days', 'ASSIGNED'),
(4, 'ASSET-1007', NOW() - INTERVAL '20 days',  'ASSIGNED');

-- Vikram Singh (id=5): 1 returned, 1 active
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, returned_at, status) VALUES
(5, 'ASSET-1008', NOW() - INTERVAL '130 days', NOW() - INTERVAL '90 days', 'RETURNED'),
(5, 'ASSET-1009', NOW() - INTERVAL '85 days',  NULL,                        'ASSIGNED');

-- Ananya Gupta (id=6): 1 active
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, status) VALUES
(6, 'ASSET-1010', NOW() - INTERVAL '120 days', 'ASSIGNED');

-- Rohan Mehta (id=7, INACTIVE): all returned
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, returned_at, status) VALUES
(7, 'ASSET-1011', NOW() - INTERVAL '110 days', NOW() - INTERVAL '45 days', 'RETURNED'),
(7, 'ASSET-1012', NOW() - INTERVAL '100 days', NOW() - INTERVAL '45 days', 'RETURNED');

-- Deepika Nair (id=8): 3 active
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, status) VALUES
(8, 'ASSET-1013', NOW() - INTERVAL '100 days', 'ASSIGNED'),
(8, 'ASSET-1014', NOW() - INTERVAL '50 days',  'ASSIGNED'),
(8, 'ASSET-1015', NOW() - INTERVAL '10 days',  'ASSIGNED');

-- Siddharth Rao (id=11): 1 active
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, status) VALUES
(11, 'ASSET-1016', NOW() - INTERVAL '70 days', 'ASSIGNED');

-- Meera Iyer (id=12, INACTIVE): 1 returned
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, returned_at, status) VALUES
(12, 'ASSET-1017', NOW() - INTERVAL '60 days', NOW() - INTERVAL '30 days', 'RETURNED');

-- Nikhil Verma (id=13): 1 active
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, status) VALUES
(13, 'ASSET-1018', NOW() - INTERVAL '50 days', 'ASSIGNED');

-- Karan Malhotra (id=15, INACTIVE): all returned
INSERT INTO asset_assignments (employee_id, asset_id, assigned_at, returned_at, status) VALUES
(15, 'ASSET-1019', NOW() - INTERVAL '35 days', NOW() - INTERVAL '15 days', 'RETURNED');
