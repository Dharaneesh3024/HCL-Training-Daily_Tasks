INSERT INTO branch (branch_id, name, city, address) VALUES
(1, 'Chennai Central', 'Chennai', '12 Poonamallee High Road'),
(2, 'Coimbatore RS Puram', 'Coimbatore', '45 DB Road, RS Puram'),
(3, 'Madurai Anna Nagar', 'Madurai', '8 Vaigai Main Road'),
(4, 'Trichy Cantonment', 'Tiruchirappalli', '27 Bharathidasan Salai'),
(5, 'Salem Junction', 'Salem', '3 Omalur Main Road');

INSERT INTO vehicle (vehicle_id, branch_id, plate, model, daily_rate, is_active) VALUES
(1, 1, 'TN01AA1000', 'Maruti Swift', 1800.00, TRUE),
(2, 2, 'TN38BH1137', 'Hyundai i20', 2000.00, TRUE),
(3, 3, 'TN59CO1274', 'Honda City', 2600.00, TRUE),
(4, 4, 'TN45DV1411', 'Toyota Innova', 3500.00, TRUE),
(5, 5, 'TN30EC1548', 'Tata Nexon', 2400.00, TRUE),
(6, 1, 'TN01FJ1685', 'Kia Seltos', 3000.00, TRUE),
(7, 2, 'TN38GQ1822', 'Mahindra XUV300', 2700.00, TRUE),
(8, 3, 'TN59HX1959', 'Hyundai Creta', 3200.00, TRUE),
(9, 4, 'TN45IE2096', 'Maruti Swift', 1800.00, TRUE),
(10, 5, 'TN30JL2233', 'Hyundai i20', 2000.00, TRUE),
(11, 1, 'TN01KS2370', 'Honda City', 2600.00, TRUE),
(12, 2, 'TN38LZ2507', 'Toyota Innova', 3500.00, TRUE),
(13, 3, 'TN59MG2644', 'Tata Nexon', 2400.00, TRUE),
(14, 4, 'TN45NN2781', 'Kia Seltos', 3000.00, TRUE),
(15, 5, 'TN30OU2918', 'Mahindra XUV300', 2700.00, TRUE),
(16, 1, 'TN01PB3055', 'Hyundai Creta', 3200.00, TRUE),
(17, 2, 'TN38QI3192', 'Maruti Swift', 1800.00, TRUE),
(18, 3, 'TN59RP3329', 'Hyundai i20', 2000.00, TRUE),
(19, 4, 'TN45SW3466', 'Honda City', 2600.00, TRUE),
(20, 5, 'TN30TD3603', 'Toyota Innova', 3500.00, TRUE),
(21, 1, 'TN01UK3740', 'Tata Nexon', 2400.00, TRUE),
(22, 2, 'TN38VR3877', 'Kia Seltos', 3000.00, FALSE),
(23, 3, 'TN59WY4014', 'Mahindra XUV300', 2700.00, TRUE),
(24, 4, 'TN45XF4151', 'Hyundai Creta', 3200.00, TRUE);

UPDATE vehicle SET category = 'Sedan' WHERE model = 'Honda City';
UPDATE vehicle SET category = 'MPV' WHERE model = 'Toyota Innova';
UPDATE vehicle SET category = 'SUV' WHERE model IN ('Tata Nexon', 'Kia Seltos', 'Mahindra XUV300', 'Hyundai Creta');

INSERT INTO maintenance_block (block_id, vehicle_id, from_date, to_date, reason) VALUES
(1, 2, '2026-12-20', '2026-12-24', 'Engine service'),
(2, 5, '2027-01-10', '2027-01-14', 'Tyre replacement'),
(3, 8, '2026-12-28', '2027-01-02', 'Accident repair'),
(4, 11, '2027-02-01', '2027-02-04', 'Routine service'),
(5, 14, '2027-01-18', '2027-01-21', 'AC repair'),
(6, 17, '2026-12-15', '2026-12-18', 'Brake inspection');
