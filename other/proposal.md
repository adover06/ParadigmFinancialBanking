# Instructions

Important Submission Rule:
This is a group project and each group must have 2 or 3 students.
Individual projects are not allowed.
Even though the project is completed as a group, each group member must submit every project task individually.
Everyone must submit their Git commit history or documented progress checkpoints showing the evolution of the project over time, including preprocessing, model development, experiments, and revisions at the end.
Project Goal:

The goal of this project is to design and implement a three-tier application that connects to a relational database and performs basic database operations.

Your application may be either:

a web application, or
a desktop application
You must use a programming interface that allows your application to communicate with the database.

Required Database API / Library:

Your project must use a database access API appropriate for your programming language.

If you use Java, you must use JDBC (Java Database Connectivity).
If you use Python, you must use a Python database connector API that directly connects Python to your relational database.
If you use another programming language, you must use that language’s standard database connectivity API / driver to connect to the database and execute SQL commands.
Do not use a full ORM (Object-Relational Mapping) such as SQLAlchemy ORM.

The expectation is that you write and execute SQL statements yourself, similar to JDBC usage in Java.

No matter which programming language you choose, your code must:

connect to the database through a database API/driver,
execute SQL statements directly,
support create, read, update, and delete operations
Three-Tier Architecture Requirement:
Your project must follow a three-tier architecture.

1. Presentation Layer
This is the part the user interacts with.

Examples:

For a web application: JSP pages, Servlets, HTML, CSS, JavaScript
For a desktop application: graphical user interface forms/screens
2. Application Layer
This layer contains the program logic.

Examples:

Java: JDBC-based DAO classes, service classes, controllers
Python: classes or functions that contain business logic and database operations
3. Data Layer
This is the relational database itself.

Examples:

MySQL
PostgreSQL
SQLite
etc.
Project Requirements
1. Database Design
ER Diagram
Include an ER diagram that clearly shows:

entities
attributes
relationships
Schema Definition
Define the database schema clearly for all tables.

Normalization
All relations must be normalized to BCNF.
You do not need to show the normalization steps.

2. Database Implementation
You must:

create at least 4 tables (groups of three must create at least 6 tables)
insert at least 15 rows in each table
make sure no fields/columns are NULL
define proper relationships using keys and constraints
3. Required SQL Operations

Your application must support the following SQL operations:

SELECT: display existing information
INSERT: add new information
UPDATE: edit existing information
DELETE: remove existing information
These operations must be executed from your application through the required database API/driver.

Functional Requirements
Your report should explain:

who the users are
how users access the system
what features the system provides
the process for each feature
the inputs and outputs of each function
Examples of features:

searching for records, adding new records, updating records, deleting records, viewing details.

Non-Functional Requirements (Optional)
You may also include non-functional requirements such as:

performance
security
scalability
accessibility
maintainability
Possible Project Ideas
You may choose one of the following topics, or propose your own approved topic.

Online Bookstore

Database: Books, authors, customers, orders, reviews
Features: User authentication, book search, order processing, review submission
Library Management System

Database: Books, members, borrow/return records, fines
Features: Book borrowing and returning, member management, fine calculation
Student Management System

Database: Students, courses, enrollments, grades
Features: Student registration, course enrollment, grade tracking
E-commerce Platform

Database: Products, customers, orders, inventory, reviews
Features: Product catalog, shopping cart, order management, customer reviews
Movie Rental System

Database: Movies, customers, rentals, returns, ratings
Features: Movie browsing, rental processing, return handling, user ratings
Hospital Management System

Database: Patients, doctors, appointments, medical records, prescriptions
Features: Patient registration, appointment scheduling, medical record management
Travel Booking System

Database: Flights, hotels, customers, bookings, payments
Features: Flight and hotel search, booking management, payment processing
Social Media Platform

Database: Users, posts, comments, likes, friendships
Features: User profile creation, post sharing, commenting, liking, friend connections
Event Management System

Database: Events, attendees, organizers, tickets
Features: Event creation, attendee registration, ticket purchase
Banking System

Database: Accounts, transactions, customers, loans
Features: Account management, fund transfers, loan processing
 

Here is a breakdown of the deliverables and due dates:

1- Group forming and Project Proposal (max two pages): by November 4

2- Project progress discussion: TBD

3- Optional in-class Project Presentation with extra points: December 2 and December 7

4- Project Presentation Video (10 minutes per group) and slides submission: December 7

5- Implementation Source Codes for the Project: December 7

6- Project Report (maximum of 10 pages): December 7

# Proposal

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
