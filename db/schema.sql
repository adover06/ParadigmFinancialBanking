CREATE TABLE Customer (
    customer_id INT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    address VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL,
    DOB DATE NOT NULL
);

CREATE TABLE Account (
    account_id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    balance REAL NOT NULL CHECK (balance >= 0),
    FOREIGN KEY (customer_id) REFERENCES Customer(customer_id)
);

CREATE TABLE Transaction (
    transaction_id INT PRIMARY KEY,
    amount REAL NOT NULL,
    account_id INT NOT NULL,
    transaction_date DATE NOT NULL,
    FOREIGN KEY (account_id) REFERENCES Account(account_id)
);

CREATE TABLE Transfer (
    transfer_id INT PRIMARY KEY,
    sender_id INT NOT NULL,
    receiver_id INT NOT NULL,
    amount REAL NOT NULL CHECK (amount > 0),
    transfer_date DATE NOT NULL,
    FOREIGN KEY (sender_id) REFERENCES Account(account_id),
    FOREIGN KEY (receiver_id) REFERENCES Account(account_id)
);

CREATE TABLE Loan (
    loan_id INT PRIMARY KEY,
    interest_rate REAL NOT NULL CHECK (interest_rate >= 0),
    loan_type VARCHAR(20) NOT NULL,
    account_id INT NOT NULL,
    start_date DATE NOT NULL,
    amount REAL NOT NULL CHECK (amount > 0),
    FOREIGN KEY (account_id) REFERENCES Account(account_id)
);

CREATE TABLE LoanPayment (
    payment_id INT PRIMARY KEY,
    loan_id INT NOT NULL,
    payment_date DATE NOT NULL,
    amount REAL NOT NULL CHECK (amount > 0),
    FOREIGN KEY (loan_id) REFERENCES Loan(loan_id)
);
