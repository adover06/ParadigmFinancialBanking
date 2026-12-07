package com.pfb.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.pfb.db.Db;
import com.pfb.model.Loan;
import com.pfb.model.LoanApplication;

/**
 * Pending loan requests. A customer creates one (INSERT); a loan officer or manager
 * then either approves it, which turns it into a Loan and deletes the request, or
 * rejects it (DELETE). Customers can also cancel their own request (DELETE).
 */
public class LoanApplicationDAO {

    private static final String COLUMNS =
        "LoanApplication.application_id, LoanApplication.account_id, LoanApplication.loan_type, "
        + "LoanApplication.amount, LoanApplication.request_date";

    // Returns the auto-generated application_id
    public int addApplication(LoanApplication application) throws SQLException {
        String sql = """
            INSERT INTO LoanApplication (account_id, loan_type, amount, request_date)
            VALUES (?, ?, ?, ?)
            """;

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ) {
            statement.setInt(1, application.getAccountId());
            statement.setString(2, application.getLoanType());
            statement.setDouble(3, application.getAmount());
            statement.setDate(4, java.sql.Date.valueOf(application.getRequestDate()));
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                application.setApplicationId(id);
                return id;
            }
        }
    }

    public LoanApplication findApplicationById(int applicationId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM LoanApplication WHERE application_id = ?";
        List<LoanApplication> list = query(sql, applicationId);
        return list.isEmpty() ? null : list.get(0);
    }

    // Pending requests made from any of the customer's accounts
    public List<LoanApplication> findApplicationsByCustomerId(int customerId) throws SQLException {
        String sql = "SELECT " + COLUMNS + """
             FROM LoanApplication, Account
            WHERE LoanApplication.account_id = Account.account_id
            AND Account.customer_id = ?
            ORDER BY LoanApplication.application_id
            """;
        return query(sql, customerId);
    }

    // Every pending request, oldest first (the employee review queue)
    public List<LoanApplication> findAllApplications() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM LoanApplication ORDER BY request_date, application_id";
        return query(sql);
    }

    // Used for reject and cancel. Returns false if the request no longer exists.
    public boolean deleteApplication(int applicationId) throws SQLException {
        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement("DELETE FROM LoanApplication WHERE application_id = ?");
        ) {
            statement.setInt(1, applicationId);
            return statement.executeUpdate() != 0;
        }
    }

    /**
     * Approves a request in one transaction: locks and deletes the application, moves
     * the funds from the master account to the borrower and inserts the Loan with the
     * approving employee as processor_id. If any step fails, nothing changes.
     *
     * The caller (App) checks that processorId is allowed to approve loans.
     * Returns the new loan_id.
     */
    public int approveApplication(int applicationId, int processorId, double interestRate, int masterAccountId) throws SQLException {
        try (Connection connection = Db.getConnection()) {
            connection.setAutoCommit(false);

            try (
                PreparedStatement select = connection.prepareStatement(
                    "SELECT " + COLUMNS + " FROM LoanApplication WHERE application_id = ? FOR UPDATE");
                PreparedStatement delete = connection.prepareStatement(
                    "DELETE FROM LoanApplication WHERE application_id = ?");
            ) {
                // FOR UPDATE locks the row so two employees can't approve the same request twice
                select.setInt(1, applicationId);
                LoanApplication application;
                try (ResultSet result = select.executeQuery()) {
                    if (!result.next()) {
                        throw new SQLException("Loan application not found");
                    }
                    application = map(result);
                }

                delete.setInt(1, applicationId);
                delete.executeUpdate();

                Loan loan = new Loan(0, interestRate, application.getLoanType(), application.getAccountId(),
                    processorId, LocalDate.now(), application.getAmount());
                int loanId = LoanDAO.fundAndInsert(connection, loan, masterAccountId);

                connection.commit();
                return loanId;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private List<LoanApplication> query(String sql, int... params) throws SQLException {
        List<LoanApplication> list = new ArrayList<>();

        try (
            Connection connection = Db.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql);
        ) {
            for (int i = 0; i < params.length; i++) {
                statement.setInt(i + 1, params[i]);
            }
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    list.add(map(result));
                }
            }
        }
        return list;
    }

    private static LoanApplication map(ResultSet result) throws SQLException {
        return new LoanApplication(
            result.getInt("application_id"),
            result.getInt("account_id"),
            result.getString("loan_type"),
            result.getDouble("amount"),
            result.getDate("request_date").toLocalDate()
        );
    }
}
