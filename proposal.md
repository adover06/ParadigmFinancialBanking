
Project Title and Team Members:
Title: Paradigm Financial Banking
Team Members: Andrew Dover (017755491), Jan David Ella (017704908), Fellip Oflas (017683341)
Introduction:
Brief Project Overview: We aim to build a secure banking system that handles all of the normal banking operations a bank would need for normal applications.
Purpose: This banking system will track traditional financial details, account data, and user data for customers of a bank. It can help manage your finances.
Objectives:
Primary Goals: Build a fully functional Banking application that allows users to keep track of savings and transactions.
Functionality Overview:  Users need to be able to create an account.  On top of this we intend to use RDBMS in order to add additional security features which will be decided later. 
Proposed Database Schema
Entities and Attributes:
Customer
customer_id (PK), name, address, email, phone number, DOBi
Account
account_id (PK), customer_id (FK), account_type, balance
Transaction
transaction_id (PK), account_id (FK), amount, transaction_date
Transfer
transfer_id (PK), sender (FK), receiver (FK), amount, transfer_date
Loan
loan_id (PK), loan_type, account_id (FK), amount, interest_rate, start_date
LoanPayment
payment_id (PK), loan_id (FK), amount, payment_date
Relationships:
1 Customer - N Accounts
1 Account - N Transactions
1 Account - N Transfers
1 Customer - N Loans
1 Loan - N LoanPayments.
Functional Requirements:
User Description: The users of the system will be for anyone who wants to manage their wallet. They can use it to borrow money from other users and transfer from one account to another. Users will be able to use the system to transfer money, ask for loans, and pay for loans.
Key Functionalities: Users should be able to create, view, and update their customer profiles. Users can open new accounts of different types and close old ones. Record deposits and withdrawals as transactions, and be able to show transaction history. Transfer money between accounts. Apply for a loan and make loan payments, showing the remaining balance after paying. 

Tools and Technologies:
Database and Technology Stack: MySQL, JavaFX, Maven, JDBC, Github
Development Environment: VS Code, Java 25


Conclusion:
Expected Outcomes: We want to be able to create a fully functional banking management system that fulfills all requirements and showcases complexity and creativity. We want to be able to put what we have learned from not only this class but other courses as well to practice.
Next Steps: 
Delegate tasks per person -  11/6
Frontend
Backend
Have a detailed ERD and schema → ERD and normalized tables -  11/9
Create database → SQL scripts + sample data - 11/11
Customer and account features → JDBC CRUD code - 11/15
Transactions and transfers → JDBC code w/ commit/rollback - 11/18
Loans and loan payments → JDBC code - 11/21
Testing / bug fixing → Test cases and fixes - 11/24
Final report + Demo → Report and presentation - 11/29
