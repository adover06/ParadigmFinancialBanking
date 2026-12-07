-- creating the database schema for Paradigm Financial Banking

DROP VIEW IF EXISTS LoanStatus;
DROP VIEW IF EXISTS CustomerSummary;
DROP TABLE IF EXISTS LoanApplication;
DROP TABLE IF EXISTS LoanPayment;
DROP TABLE IF EXISTS Loan;
DROP TABLE IF EXISTS Transfer;
DROP TABLE IF EXISTS Transaction;
DROP TABLE IF EXISTS Account;
DROP TABLE IF EXISTS Employee;
DROP TABLE IF EXISTS Customer;

CREATE TABLE Customer (
    customer_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    address VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL,
    DOB DATE NOT NULL
);

CREATE TABLE Account (
    account_id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    balance REAL NOT NULL CHECK (balance >= 0),
    FOREIGN KEY (customer_id) REFERENCES Customer(customer_id),
    CHECK (account_type IN ('CHECKING', 'SAVINGS', 'MASTER'))
);

CREATE TABLE Transaction (
    transaction_id INT AUTO_INCREMENT PRIMARY KEY,
    amount REAL NOT NULL,
    account_id INT NOT NULL,
    transaction_date DATE NOT NULL,
    FOREIGN KEY (account_id) REFERENCES Account(account_id)
);

CREATE TABLE Transfer (
    transfer_id INT AUTO_INCREMENT PRIMARY KEY,
    sender_id INT NOT NULL,
    receiver_id INT NOT NULL,
    amount REAL NOT NULL CHECK (amount > 0),
    transfer_date DATE NOT NULL,
    FOREIGN KEY (sender_id) REFERENCES Account(account_id),
    FOREIGN KEY (receiver_id) REFERENCES Account(account_id),
    CHECK (sender_id <> receiver_id)
);

CREATE TABLE Employee (
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL,
    position VARCHAR(30) NOT NULL,
    hire_date DATE NOT NULL,
    CHECK (position IN ('MANAGER', 'LOAN_OFFICER', 'TELLER'))
);

CREATE TABLE Loan (
    loan_id INT AUTO_INCREMENT PRIMARY KEY,
    interest_rate DECIMAL(5,2) NOT NULL CHECK (interest_rate >= 0),
    loan_type VARCHAR(20) NOT NULL,
    account_id INT NOT NULL,
    processor_id INT,
    start_date DATE NOT NULL,
    amount DECIMAL(12,2) NOT NULL CHECK (amount > 0),
    FOREIGN KEY (account_id) REFERENCES Account(account_id),
    FOREIGN KEY (processor_id) REFERENCES Employee(employee_id)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CHECK (loan_type IN ('PERSONAL', 'AUTO', 'HOME'))
);

CREATE TABLE LoanPayment (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    loan_id INT NOT NULL,
    payment_date DATE NOT NULL,
    amount REAL NOT NULL CHECK (amount > 0),
    FOREIGN KEY (loan_id) REFERENCES Loan(loan_id)
);

-- A customer's pending request for a loan. Approving it creates a Loan row
-- (with the approving employee as processor_id) and deletes the application;
-- rejecting or cancelling it just deletes it. So every row here is pending.
CREATE TABLE LoanApplication (
    application_id INT AUTO_INCREMENT PRIMARY KEY,
    account_id INT NOT NULL,
    loan_type VARCHAR(20) NOT NULL,
    amount DECIMAL(12,2) NOT NULL CHECK (amount > 0),
    request_date DATE NOT NULL,
    FOREIGN KEY (account_id) REFERENCES Account(account_id)
        ON DELETE CASCADE,
    CHECK (loan_type IN ('PERSONAL', 'AUTO', 'HOME'))
);

CREATE VIEW LoanStatus AS
SELECT Loan.loan_id, Loan.interest_rate, Loan.loan_type, Loan.account_id, Loan.processor_id,
       Loan.start_date, Loan.amount, SUM(LoanPayment.amount) AS amount_paid
FROM Loan LEFT OUTER JOIN LoanPayment ON Loan.loan_id = LoanPayment.loan_id
GROUP BY Loan.loan_id;

CREATE VIEW CustomerSummary AS
SELECT Customer.customer_id, COUNT(Account.account_id) AS num_accounts,
       SUM(Account.balance) AS total_balance
FROM Customer LEFT OUTER JOIN Account ON Customer.customer_id = Account.customer_id
GROUP BY Customer.customer_id;

CREATE TRIGGER TransferDebit
AFTER INSERT ON Transfer
FOR EACH ROW
UPDATE Account SET balance = balance - NEW.amount WHERE account_id = NEW.sender_id;

CREATE TRIGGER TransferCredit
AFTER INSERT ON Transfer
FOR EACH ROW
UPDATE Account SET balance = balance + NEW.amount WHERE account_id = NEW.receiver_id;
