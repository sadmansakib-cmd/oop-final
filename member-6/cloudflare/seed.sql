INSERT OR IGNORE INTO users (id, user_type, full_name, email, password_hash, role, admin_level, assigned_beat, organization_name) VALUES
(1, 'ADMIN', 'Tariq Mahmud', 'admin@aegisgroup.com', '8RI/bhKerXnBmp/Pq1k+iw==:Eek2M+cmZp7/34aR19oWXsTqGJkkTVU35wcOCnRiu/c=', 'ADMIN', 'SUPER_ADMIN', NULL, NULL),
(2, 'EDITOR', 'Nusrat Jahan', 'editor@aegisgroup.com', '7uN/sDJntz7CqWBzsYIDfw==:gbXVrLrrB0xYLxdrAY144TNuQC/YhlL2GTXW58Fj7Kg=', 'EDITOR', NULL, 'Corporate News & Catalog', NULL);

INSERT OR IGNORE INTO business_divisions (id, code, name, sector_summary, head_name) VALUES
(1, 'DIV-HC', 'Healthcare & Pharmaceuticals', 'Quality-certified nutritional supplements, oral hydration therapies, and precision home diagnostic devices.', 'Dr. Farhana Kabir'),
(2, 'DIV-CB', 'Consumer Brands & Home Care', 'Trusted household hygiene solutions, botanical home care, and single-origin kitchen staples.', 'Imran Chowdhury'),
(3, 'DIV-AG', 'Agribusiness & Crop Science', 'Climate-resilient hybrid seeds, soil nutrition inputs, and field agronomy advisory for growers.', 'Engr. Shafiqul Islam'),
(4, 'DIV-RL', 'Retail & Cold-Chain Logistics', 'Modern neighborhood retail outlets, sustainable packaging, and temperature-controlled distribution hubs.', 'Samira Rahman');

INSERT OR IGNORE INTO brands (id, name, tagline, origin_country, division_id) VALUES
(1, 'VitaPure Pharma', 'Science-guided everyday wellness', 'Bangladesh', 1),
(2, 'MediCare Diagnostics', 'Reliable home health monitoring', 'Bangladesh', 1),
(3, 'FreshHome Care', 'Clean, mindful living essentials', 'Bangladesh', 2),
(4, 'PureHarvest Foods', 'Wholesome, traceable kitchen staples', 'Bangladesh', 2),
(5, 'AgroYield Seeds', 'Resilient harvests for regional growers', 'Bangladesh', 3),
(6, 'MetroMart Express', 'Everyday neighborhood convenience', 'Bangladesh', 4);

INSERT OR IGNORE INTO products (id, sku, name, price, stock_quantity, unit, description, active, brand_id) VALUES
(1, 'VP-101', 'VitaPure Daily Multivitamin', 420.00, 150, '30 Tablets', 'Balanced 22-nutrient daily formula supporting immunity, energy metabolism, and cellular health.', 1, 1),
(2, 'VP-102', 'VitaPure Electrolyte Hydration', 180.00, 320, '10 Sachets', 'WHO-aligned oral rehydration salts blend formulated for rapid electrolyte replenishment.', 1, 1),
(3, 'MC-201', 'MediCare Digital Thermometer', 550.00, 85, '1 Unit', 'Fast-read clinical digital thermometer with waterproof tip, fever alert, and memory recall.', 1, 2),
(4, 'MC-202', 'MediCare Upper-Arm BP Monitor', 2850.00, 45, '1 Kit', 'Automatic oscillometric blood pressure monitor with wide-range cuff and 90-reading memory.', 1, 2),
(5, 'FH-301', 'FreshHome Citrus Surface Sanitizer', 260.00, 210, '500 ml', 'Fast-acting multi-surface disinfectant spray with natural citrus extract and streak-free finish.', 1, 3),
(6, 'FH-302', 'FreshHome Botanical Dish Gel', 195.00, 180, '400 ml', 'Concentrated plant-derived dishwashing liquid engineered to cut grease while staying gentle on hands.', 1, 3),
(7, 'PH-401', 'PureHarvest Chinigura Aromatic Rice', 165.00, 400, '1 kg Pack', 'Carefully milled aged aromatic Chinigura rice sourced directly from northern partner farms.', 1, 4),
(8, 'PH-402', 'PureHarvest Cold-Pressed Mustard Oil', 310.00, 240, '500 ml', 'First-press pure mustard oil extracted at controlled temperatures to preserve aroma and nutrients.', 1, 4),
(9, 'AY-501', 'AgroYield Hybrid Paddy Seed', 490.00, 140, '2 kg Bag', 'High-yielding, drought-tolerant paddy seed variety tested across major river basin soil zones.', 1, 5),
(10, 'AY-502', 'AgroYield High-Yield Maize Seed', 620.00, 110, '2 kg Bag', 'Vigorous hybrid maize seed engineered for uniform cob maturity and strong stalk stability.', 1, 5),
(11, 'MM-601', 'MetroMart Reusable Woven Tote', 95.00, 500, '1 Bag', 'Heavy-duty woven shopping tote designed for zero-plastic daily grocery and pharmacy runs.', 1, 6),
(12, 'MM-602', 'MetroMart Insulated Cold-Pack Bag', 440.00, 125, '1 Bag', 'Thermal-lined carry bag maintaining chilled temperatures for sensitive foods and wellness items.', 1, 6);

INSERT OR IGNORE INTO departments (id, code, name, location) VALUES
(1, 'DEPT-CC', 'Corporate Communications', 'Dhaka Corporate HQ - Floor 6'),
(2, 'DEPT-QA', 'Quality Assurance', 'Gazipur Manufacturing Complex'),
(3, 'DEPT-SC', 'Supply Chain & Logistics', 'Narayanganj Distribution Hub');

INSERT OR IGNORE INTO employees (id, employee_code, full_name, job_title, email, department_id) VALUES
(1, 'EMP-101', 'Nusrat Jahan', 'Senior Editorial Lead', 'nusrat.jahan@aegisgroup.com', 1),
(2, 'EMP-102', 'Rafiul Karim', 'Media Relations Specialist', 'rafiul.karim@aegisgroup.com', 1),
(3, 'EMP-201', 'Dr. Mahmud Hasan', 'QA Compliance Manager', 'mahmud.hasan@aegisgroup.com', 2),
(4, 'EMP-202', 'Tasnim Akter', 'Microbiology Analyst', 'tasnim.akter@aegisgroup.com', 2),
(5, 'EMP-301', 'Kamrul Hossain', 'Distribution Coordinator', 'kamrul.hossain@aegisgroup.com', 3);

INSERT OR IGNORE INTO news_items (id, title, category, content, author_name, published, published_at, created_at) VALUES
(1, 'Green Packaging Transition Across Consumer Lines', 'Sustainability', 'Aegis Consolidated Industries announced a phased shift to 100% recyclable FSC-certified cartons across FreshHome Care and PureHarvest Foods packaging lines, reducing annual virgin plastic usage by an estimated 38% across distribution centers.', 'Corporate Communications Desk', 1, '2026-12-06T09:00:00Z', '2026-12-06T09:00:00Z'),
(2, 'Automated Analytical Quality Lab Commissioned in Gazipur', 'Healthcare', 'Our Gazipur pharmaceutical quality assurance facility completed full validation trials with expanded HPLC and microbiological testing capacity, accelerating batch release timelines for VitaPure Pharma and MediCare Diagnostics products.', 'Nusrat Jahan', 1, '2026-12-05T10:30:00Z', '2026-12-05T10:30:00Z'),
(3, 'Digital Soil Advisory Service Reaches 5,000 Partner Farms', 'Agribusiness', 'The AgroYield agronomy extension team expanded localized crop-calendar and micronutrient alerts to 5,000 partner growers across Rajshahi, Bogura, and Rangpur ahead of the upcoming planting cycle.', 'Agri Advisory Desk', 1, '2026-12-04T08:15:00Z', '2026-12-04T08:15:00Z'),
(4, 'Nationwide Cold-Chain Fleet Expansion Completed', 'Logistics', 'MetroMart Express and Supply Chain Operations commissioned 24 temperature-monitored delivery vehicles connecting Dhaka, Chattogram, and Sylhet hubs to ensure unbroken freshness for perishables and healthcare supplies.', 'Operations Desk', 1, '2026-12-03T11:45:00Z', '2026-12-03T11:45:00Z'),
(5, 'Annual Sustainability & ESG Impact Report Draft', 'Corporate', 'Draft executive summary outlining carbon reduction milestones, water stewardship investments at Gazipur, and smallholder farmer income gains for the upcoming stakeholder briefing.', 'Nusrat Jahan', 0, NULL, '2026-12-06T07:00:00Z');

INSERT OR IGNORE INTO events (id, title, location, description, event_date, published, published_at) VALUES
(1, 'Annual Healthcare & Consumer Innovation Summit 2027', 'International Convention City Bashundhara, Dhaka', 'Flagship corporate showcase uniting healthcare specialists, retail partners, and supply-chain leaders to preview upcoming VitaPure formulations, home diagnostic tools, and eco-certified household lines.', '2026-12-31', 1, '2026-12-01T09:00:00Z'),
(2, 'National Agri-Tech & Hybrid Crop Field Symposium', 'Bogura Agronomy Research Station', 'Full-day field exhibition demonstrating drought-tolerant paddy trials, precision irrigation scheduling, and on-site soil health diagnostics with AgroYield agronomists.', '2027-01-20', 1, '2026-12-01T09:00:00Z'),
(3, 'Gazipur Quality & GMP Compliance Open House', 'Gazipur Manufacturing Complex', 'Guided facility walkthrough for institutional buyers and quality auditors covering automated analytical laboratories, sterile packaging workflows, and batch traceability standards.', '2027-02-04', 1, '2026-12-01T09:00:00Z'),
(4, 'Cold-Chain Retail Logistics Forum Chattogram', 'Radisson Blu Bay View, Chattogram', 'Regional partner roundtable focused on port-to-shelf cold-chain reliability, inventory forecasting, and MetroMart Express hub expansion across coastal districts.', '2027-02-19', 1, '2026-12-01T09:00:00Z'),
(5, 'Internal Supply Chain Efficiency Workshop', 'Dhaka Corporate HQ', 'Quarterly operational alignment session for warehouse managers and regional distribution leads.', '2026-12-21', 0, NULL);

INSERT OR IGNORE INTO app_meta (key, value) VALUES
('total_broadcasts_sent', '0');
