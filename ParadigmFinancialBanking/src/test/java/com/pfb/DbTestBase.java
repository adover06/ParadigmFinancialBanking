package com.pfb;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;

import com.pfb.db.Db;

/**
 * Base class for the DAO integration tests.
 *
 * The tests run against the real MySQL database configured in .env (through JDBC),
 * so every test builds its own fixture rows (customers, accounts, employees) and
 * removes everything it created in {@link #cleanUp()}. Seed data from db/init.sql
 * and the real bank master account are never modified: tests that need a "master"
 * account create a throwaway one with {@link #createAccount}.
 *
 * If the database cannot be reached, the tests are skipped instead of failing.
 */
public abstract class DbTestBase {

    protected static final double DELTA = 0.001;

    private final List<Integer> customerIds = new ArrayList<>();
    private final List<Integer> accountIds = new ArrayList<>();
    private final List<Integer> employeeIds = new ArrayList<>();

    @BeforeAll
    static void requireDatabase() {
        boolean reachable;
        try (Connection ignored = Db.getConnection()) {
            reachable = true;
        } catch (Exception e) {
            reachable = false;
        }
        assumeTrue(reachable, "Database not reachable - skipping integration tests");
    }

    // ---------- fixture helpers ----------

    /** A unique email so tests never collide with seed data or each other (email is UNIQUE). */
    protected static String uniqueEmail() {
        return "test-" + UUID.randomUUID() + "@pfb-test.com";
    }

    protected int createCustomer() throws SQLException {
        int id = insert("""
            INSERT INTO Customer (name, address, email, phone_number, DOB)
            VALUES ('Test Customer', '1 Test Street', ?, '555-9999', '1990-01-01')
            """, uniqueEmail());
        customerIds.add(id);
        return id;
    }

    protected int createAccount(int customerId, String type, double balance) throws SQLException {
        int id = insert("INSERT INTO Account (customer_id, account_type, balance) VALUES (?, ?, ?)",
            customerId, type, balance);
        accountIds.add(id);
        return id;
    }

    protected int createEmployee(String position) throws SQLException {
        int id = insert("""
            INSERT INTO Employee (name, email, phone_number, position, hire_date)
            VALUES ('Test Employee', ?, '555-8888', ?, '2024-01-01')
            """, uniqueEmail(), position);
        employeeIds.add(id);
        return id;
    }

    /** Registers a row created through a DAO so it gets cleaned up too. */
    protected void trackCustomer(int id) { customerIds.add(id); }
    protected void trackAccount(int id) { accountIds.add(id); }
    protected void trackEmployee(int id) { employeeIds.add(id); }

    // ---------- query helpers ----------

    protected double balanceOf(int accountId) throws SQLException {
        try (Connection c = Db.getConnection();
             PreparedStatement s = c.prepareStatement("SELECT balance FROM Account WHERE account_id = ?")) {
            s.setInt(1, accountId);
            try (ResultSet r = s.executeQuery()) {
                if (!r.next()) throw new SQLException("No account " + accountId);
                return r.getDouble(1);
            }
        }
    }

    /** Runs a COUNT(*) query with one int parameter. */
    protected int count(String sql, int param) throws SQLException {
        try (Connection c = Db.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setInt(1, param);
            try (ResultSet r = s.executeQuery()) {
                r.next();
                return r.getInt(1);
            }
        }
    }

    /** An id that is guaranteed not to exist in the given table. */
    protected int missingId(String table, String idColumn) throws SQLException {
        try (Connection c = Db.getConnection(); Statement s = c.createStatement();
             ResultSet r = s.executeQuery("SELECT COALESCE(MAX(" + idColumn + "), 0) + 100000 FROM " + table)) {
            r.next();
            return r.getInt(1);
        }
    }

    private int insert(String sql, Object... params) throws SQLException {
        try (Connection c = Db.getConnection();
             PreparedStatement s = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (int i = 0; i < params.length; i++) {
                s.setObject(i + 1, params[i]);
            }
            s.executeUpdate();
            try (ResultSet keys = s.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    // ---------- cleanup ----------

    /** Deletes every row the test created, children first so foreign keys are satisfied. */
    @AfterEach
    void cleanUp() throws SQLException {
        try (Connection c = Db.getConnection()) {
            for (int account : accountIds) {
                exec(c, "DELETE FROM LoanApplication WHERE account_id = ?", account);
                exec(c, "DELETE FROM LoanPayment WHERE loan_id IN (SELECT loan_id FROM Loan WHERE account_id = ?)", account);
                exec(c, "DELETE FROM Loan WHERE account_id = ?", account);
                exec(c, "DELETE FROM Transfer WHERE sender_id = ? OR receiver_id = ?", account, account);
                exec(c, "DELETE FROM Transaction WHERE account_id = ?", account);
            }
            for (int employee : employeeIds) {
                exec(c, "DELETE FROM LoanPayment WHERE loan_id IN (SELECT loan_id FROM Loan WHERE processor_id = ?)", employee);
                exec(c, "DELETE FROM Loan WHERE processor_id = ?", employee);
            }
            for (int account : accountIds) exec(c, "DELETE FROM Account WHERE account_id = ?", account);
            for (int customer : customerIds) exec(c, "DELETE FROM Customer WHERE customer_id = ?", customer);
            for (int employee : employeeIds) exec(c, "DELETE FROM Employee WHERE employee_id = ?", employee);
        }
        accountIds.clear();
        customerIds.clear();
        employeeIds.clear();
    }

    private static void exec(Connection c, String sql, int... params) throws SQLException {
        try (PreparedStatement s = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) s.setInt(i + 1, params[i]);
            s.executeUpdate();
        }
    }
}
