-- Seed data for Paradigm Financial Banking.
-- Run create_schema.sql before this file.
-- The insert order follows the foreign-key dependencies.

INSERT INTO Customer (name, address, email, phone_number, DOB)
VALUES
    ('Paradigm Financial Bank', '1 Washington Square', 'bank@pfb.com', '555-0100', '2000-01-01'),
    ('Liam Rodriguez', '18 Willow Lane', 'liam.rodriguez@pfb.com', '555-0102', '1981-02-02'),
    ('Aisha Patel', '309 Oak Street', 'aisha.patel@pfb.com', '555-0103', '1982-03-03'),
    ('Noah Williams', '56 Pine Road', 'noah.williams@pfb.com', '555-0104', '1983-04-04'),
    ('Elena Garcia', '921 Maple Drive', 'elena.garcia@pfb.com', '555-0105', '1984-05-05'),
    ('Marcus Chen', '144 Birch Boulevard', 'marcus.chen@pfb.com', '555-0106', '1985-06-06'),
    ('Sofia Nguyen', '67 Aspen Court', 'sofia.nguyen@pfb.com', '555-0107', '1986-07-07'),
    ('Ethan Brooks', '503 Lakeview Terrace', 'ethan.brooks@pfb.com', '555-0108', '1987-08-08'),
    ('Priya Shah', '281 Meadow Street', 'priya.shah@pfb.com', '555-0109', '1988-09-09'),
    ('Daniel Kim', '815 Sunset Avenue', 'daniel.kim@pfb.com', '555-0110', '1989-10-10'),
    ('Grace Miller', '39 Orchard Lane', 'grace.miller@pfb.com', '555-0111', '1990-11-11'),
    ('Julian Foster', '620 River Road', 'julian.foster@pfb.com', '555-0112', '1991-12-12'),
    ('Nina Okafor', '77 Highland Drive', 'nina.okafor@pfb.com', '555-0113', '1992-01-13'),
    ('Oliver Bennett', '412 Parkside Street', 'oliver.bennett@pfb.com', '555-0114', '1993-02-14'),
    ('Camila Torres', '196 Garden Avenue', 'camila.torres@pfb.com', '555-0115', '1994-03-15'),
    ('Maya Thompson', '742 Cedar Avenue', 'maya.thompson@pfb.com', '555-0101', '1980-01-01');

INSERT INTO Employee (name, email, phone_number, position, hire_date)
VALUES
    ('Rachel Morgan', 'rachel.morgan@pfb.com', '555-0201', 'MANAGER', '2020-01-10'),
    ('Andre Wallace', 'andre.wallace@pfb.com', '555-0202', 'LOAN_OFFICER', '2020-02-10'),
    ('Kelsey Hart', 'kelsey.hart@pfb.com', '555-0203', 'TELLER', '2020-03-10'),
    ('Victor Alvarez', 'victor.alvarez@pfb.com', '555-0204', 'LOAN_OFFICER', '2020-04-10'),
    ('Hannah Price', 'hannah.price@pfb.com', '555-0205', 'TELLER', '2020-05-10'),
    ('Samuel Reed', 'samuel.reed@pfb.com', '555-0206', 'MANAGER', '2020-06-10'),
    ('Jasmine Cole', 'jasmine.cole@pfb.com', '555-0207', 'TELLER', '2020-07-10'),
    ('Thomas Grant', 'thomas.grant@pfb.com', '555-0208', 'LOAN_OFFICER', '2020-08-10'),
    ('Leah Sinclair', 'leah.sinclair@pfb.com', '555-0209', 'TELLER', '2020-09-10'),
    ('Michael Owens', 'michael.owens@pfb.com', '555-0210', 'MANAGER', '2020-10-10'),
    ('Tara Whitaker', 'tara.whitaker@pfb.com', '555-0211', 'TELLER', '2020-11-10'),
    ('Benjamin Cruz', 'benjamin.cruz@pfb.com', '555-0212', 'LOAN_OFFICER', '2020-12-10'),
    ('Monica Ellis', 'monica.ellis@pfb.com', '555-0213', 'TELLER', '2021-01-10'),
    ('Derek Lawson', 'derek.lawson@pfb.com', '555-0214', 'MANAGER', '2021-02-10'),
    ('Amelia Rhodes', 'amelia.rhodes@pfb.com', '555-0215', 'TELLER', '2021-03-10');

-- Account 1 is the bank master account, owned by customer 1 (the bank itself).
INSERT INTO Account (customer_id, account_type, balance)
VALUES
    (1, 'MASTER', 100000.00),
    (2, 'SAVINGS', 2100.00),
    (3, 'CHECKING', 3200.00),
    (4, 'SAVINGS', 4300.00),
    (5, 'CHECKING', 5400.00),
    (6, 'SAVINGS', 6500.00),
    (7, 'CHECKING', 7600.00),
    (8, 'SAVINGS', 8700.00),
    (9, 'CHECKING', 9800.00),
    (10, 'SAVINGS', 10900.00),
    (11, 'CHECKING', 12000.00),
    (12, 'SAVINGS', 13100.00),
    (13, 'CHECKING', 14200.00),
    (14, 'SAVINGS', 15300.00),
    (15, 'CHECKING', 16400.00);


INSERT INTO Transaction (amount, account_id, transaction_date)
VALUES
    (100.00, 1, '2026-01-02'),
    (200.00, 2, '2026-01-03'),
    (300.00, 3, '2026-01-04'),
    (400.00, 4, '2026-01-05'),
    (500.00, 5, '2026-01-06'),
    (600.00, 6, '2026-01-07'),
    (700.00, 7, '2026-01-08'),
    (800.00, 8, '2026-01-09'),
    (900.00, 9, '2026-01-10'),
    (1000.00, 10, '2026-01-11'),
    (1100.00, 11, '2026-01-12'),
    (1200.00, 12, '2026-01-13'),
    (1300.00, 13, '2026-01-14'),
    (1400.00, 14, '2026-01-15'),
    (1500.00, 15, '2026-01-16');

INSERT INTO Transfer (sender_id, receiver_id, amount, transfer_date)
VALUES
    (2, 3, 10.00, '2026-02-01'),
    (3, 4, 20.00, '2026-02-02'),
    (4, 5, 30.00, '2026-02-03'),
    (5, 6, 40.00, '2026-02-04'),
    (6, 7, 50.00, '2026-02-05'),
    (7, 8, 60.00, '2026-02-06'),
    (8, 9, 70.00, '2026-02-07'),
    (9, 10, 80.00, '2026-02-08'),
    (10, 11, 90.00, '2026-02-09'),
    (11, 12, 100.00, '2026-02-10'),
    (12, 13, 110.00, '2026-02-11'),
    (13, 14, 120.00, '2026-02-12'),
    (14, 15, 130.00, '2026-02-13'),
    (15, 2, 140.00, '2026-02-14'),
    (2, 15, 150.00, '2026-02-15');

INSERT INTO Loan (interest_rate, loan_type, account_id, processor_id, start_date, amount)
VALUES
    (5.00, 'PERSONAL', 2, 1, '2026-03-01', 1000.00),
    (5.25, 'AUTO', 3, 2, '2026-03-02', 2000.00),
    (5.50, 'HOME', 4, 4, '2026-03-03', 3000.00),
    (5.75, 'PERSONAL', 5, 6, '2026-03-04', 4000.00),
    (6.00, 'AUTO', 6, 8, '2026-03-05', 5000.00),
    (6.25, 'HOME', 7, 10, '2026-03-06', 6000.00),
    (6.50, 'PERSONAL', 8, 12, '2026-03-07', 7000.00),
    (6.75, 'AUTO', 9, 14, '2026-03-08', 8000.00),
    (7.00, 'HOME', 10, 1, '2026-03-09', 9000.00),
    (7.25, 'PERSONAL', 11, 2, '2026-03-10', 10000.00),
    (7.50, 'AUTO', 12, 4, '2026-03-11', 11000.00),
    (7.75, 'HOME', 13, 6, '2026-03-12', 12000.00),
    (8.00, 'PERSONAL', 14, 8, '2026-03-13', 13000.00),
    (8.25, 'AUTO', 15, 10, '2026-03-14', 14000.00),
    (8.50, 'PERSONAL', 2, 12, '2026-03-15', 1500.00);

INSERT INTO LoanPayment (loan_id, payment_date, amount)
VALUES
    (1, '2026-04-01', 100.00),
    (2, '2026-04-02', 200.00),
    (3, '2026-04-03', 300.00),
    (4, '2026-04-04', 400.00),
    (5, '2026-04-05', 500.00),
    (6, '2026-04-06', 600.00),
    (7, '2026-04-07', 700.00),
    (8, '2026-04-08', 800.00),
    (9, '2026-04-09', 900.00),
    (10, '2026-04-10', 1000.00),
    (11, '2026-04-11', 1100.00),
    (12, '2026-04-12', 1200.00),
    (13, '2026-04-13', 1300.00),
    (14, '2026-04-14', 1400.00),
    (15, '2026-04-15', 150.00);

-- Pending loan requests waiting for a loan officer or manager.
INSERT INTO LoanApplication (account_id, loan_type, amount, request_date)
VALUES
    (2, 'PERSONAL', 500.00, '2026-11-10'),
    (3, 'AUTO', 1000.00, '2026-11-11'),
    (4, 'HOME', 1500.00, '2026-11-12'),
    (5, 'PERSONAL', 2000.00, '2026-11-13'),
    (6, 'AUTO', 2500.00, '2026-11-14'),
    (7, 'HOME', 3000.00, '2026-11-15'),
    (8, 'PERSONAL', 3500.00, '2026-11-16'),
    (9, 'AUTO', 4000.00, '2026-11-17'),
    (10, 'HOME', 4500.00, '2026-11-18'),
    (11, 'PERSONAL', 5000.00, '2026-11-19'),
    (12, 'AUTO', 5500.00, '2026-11-20'),
    (13, 'HOME', 6000.00, '2026-11-21'),
    (14, 'PERSONAL', 6500.00, '2026-11-22'),
    (15, 'AUTO', 7000.00, '2026-11-23'),
    (2, 'HOME', 7500.00, '2026-11-24');
