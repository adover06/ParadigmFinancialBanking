-- inserting inital data into the database for Paradigm Financial Banking

INSERT INTO Customer (name, address, email, phone_number, DOB)
VALUES
    ('John Doe', '123 Main St', 'bank@pfb.com', '555-1234', '1980-01-01');

INSERT INTO Employee (name, email, phone_Number, position, hire_date)
VALUES
    ('Jan David Ella', 'jan@pfb.com', '415-1001', 'LOAN_OFFICER', '2026-01-01');

INSERT INTO Account (customer_id, account_type, balance)
VALUES
    (1, 'SAVINGS', 1000.00);

INSERT INTO Loan (interest_rate, loan_type, account_id, processor_id, start_date, amount)
VALUES
    (5.0, 'PERSONAL', 1, 1, '2026-01-01', 5000.00);

INSERT INTO Transaction (amount, account_id, transaction_date)
VALUES
    (100.00, 1, '2026-01-02');

INSERT INTO Transfer (sender_id, receiver_id, amount, transfer_date)
VALUES
    (1, 1, 50.00, '2026-01-03');

insert into LoanPayment (loan_id, payment_date, amount)
VALUES
    (1, '2026-01-04', 100.00);