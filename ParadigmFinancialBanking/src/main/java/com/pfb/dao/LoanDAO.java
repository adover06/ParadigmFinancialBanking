package com.pfb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.pfb.db.Db;
import com.pfb.model.Loan;

public class LoanDAO {

    // amount_paid is the total of the loan's payments (0 if none), used for the remaining balance
    static final String LOAN_COLUMNS =
        "Loan.loan_id, Loan.interest_rate, Loan.loan_type, Loan.account_id, Loan.processor_id, Loan.start_date, Loan.amount, "
        + "COALESCE((SELECT SUM(LoanPayment.amount) FROM LoanPayment WHERE LoanPayment.loan_id = Loan.loan_id), 0) AS amount_paid";

    // Inserts a Loan row only (no money movement). Returns the auto-generated loan_id.
    public int addLoan(Loan loan) throws SQLException {
        String sql = """
            INSERT INTO Loan (interest_rate, loan_type, account_id, processor_id, start_date, amount)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ) {
            bindInsert(statement, loan);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                loan.setLoanId(id);
                return id;
            }
        }
    }

    /**
     * Grants a loan in a single transaction: moves the funds from the bank's master
     * account into the borrower's account and records the Loan with the granting
     * employee as processor_id.
     *
     * The caller (App) is responsible for checking that loan.getProcessorId() is an
     * employee allowed to grant loans; the FK on processor_id guarantees it is at
     * least a real employee.
     */
    public int grantLoan(Loan loan, int masterAccountId) throws SQLException {
        try (Connection connection = Db.getConnection()) {
            connection.setAutoCommit(false);

            try {
                int id = fundAndInsert(connection, loan, masterAccountId);
                connection.commit();
                return id;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    /**
     * Moves the loan amount from the master account to the borrower and inserts the
     * Loan row, using the caller's connection so it can be part of a larger
     * transaction (see LoanApplicationDAO.approveApplication). Does not commit.
     */
    static int fundAndInsert(Connection connection, Loan loan, int masterAccountId) throws SQLException {
        try (
            PreparedStatement debit = connection.prepareStatement("UPDATE Account SET balance = balance - ? WHERE account_id = ?");
            PreparedStatement credit = connection.prepareStatement("UPDATE Account SET balance = balance + ? WHERE account_id = ?");
            PreparedStatement insert = connection.prepareStatement("""
                INSERT INTO Loan (interest_rate, loan_type, account_id, processor_id, start_date, amount)
                VALUES (?, ?, ?, ?, ?, ?)
                """, Statement.RETURN_GENERATED_KEYS);
        ) {
            debit.setDouble(1, loan.getAmount());
            debit.setInt(2, masterAccountId);
            if (debit.executeUpdate() == 0) {
                throw new SQLException("Master account not found");
            }

            credit.setDouble(1, loan.getAmount());
            credit.setInt(2, loan.getAccountId());
            if (credit.executeUpdate() == 0) {
                throw new SQLException("Account not found");
            }

            bindInsert(insert, loan);
            insert.executeUpdate();

            try (ResultSet keys = insert.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                loan.setLoanId(id);
                return id;
            }
        }
    }

    public Loan findLoanById(int loanId) {
        String sql = """
            SELECT LoanStatus.*, Employee.name AS processor_name
            FROM LoanStatus
            LEFT JOIN Employee ON Employee.employee_id = LoanStatus.processor_id
            WHERE LoanStatus.loan_id = ?
            """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, loanId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapLoanWithProcessorName(result);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // All loans held by any of the customer's accounts
    public List<Loan> findLoansByCustomerId(int customerId) throws SQLException {
        String sql = """
            SELECT LoanStatus.*, Employee.name AS processor_name
            FROM LoanStatus
            JOIN Account ON LoanStatus.account_id = Account.account_id
            LEFT JOIN Employee ON Employee.employee_id = LoanStatus.processor_id
            WHERE Account.customer_id = ?
            ORDER BY LoanStatus.loan_id
            """;
        return findLoans(sql, customerId);
    }

    // All loans granted by a given employee
    public List<Loan> findLoansByProcessorId(int employeeId) throws SQLException {
        String sql = """
            SELECT LoanStatus.*, Employee.name AS processor_name
            FROM LoanStatus
            LEFT JOIN Employee ON Employee.employee_id = LoanStatus.processor_id
            WHERE LoanStatus.processor_id = ?
            ORDER BY LoanStatus.loan_id
            """;
        return findLoans(sql, employeeId);
    }

    private List<Loan> findLoans(String sql, int param) throws SQLException {
        List<Loan> list = new ArrayList<>();

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            statement.setInt(1, param);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    list.add(mapLoanWithProcessorName(result));
                }
            }
        }
        return list;
    }

    private static void bindInsert(PreparedStatement statement, Loan loan) throws SQLException {
        statement.setDouble(1, loan.getInterestRate());
        statement.setString(2, loan.getLoanType());
        statement.setInt(3, loan.getAccountId());
        statement.setInt(4, loan.getProcessorId());
        statement.setDate(5, java.sql.Date.valueOf(loan.getStartDate()));
        statement.setDouble(6, loan.getAmount());
    }

    static Loan mapLoan(ResultSet result) throws SQLException {
        Loan loan = new Loan(
            result.getInt("loan_id"),
            result.getDouble("interest_rate"),
            result.getString("loan_type"),
            result.getInt("account_id"),
            result.getInt("processor_id"),
            result.getDate("start_date").toLocalDate(),
            result.getDouble("amount")
        );
        loan.setAmountPaid(result.getDouble("amount_paid"));
        return loan;
    }

    private static Loan mapLoanWithProcessorName(ResultSet result) throws SQLException {
        Loan loan = mapLoan(result);
        loan.setProcessorName(result.getString("processor_name"));
        return loan;
    }
}
