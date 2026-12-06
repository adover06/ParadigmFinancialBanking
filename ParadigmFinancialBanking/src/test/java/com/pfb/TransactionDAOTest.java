package com.pfb;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.pfb.dao.TransactionDAO;
import com.pfb.model.Transaction;

/** deposits and withdrawals (positive / negative transaction amounts). */
class TransactionDAOTest extends DbTestBase {

    private final TransactionDAO dao = new TransactionDAO();
    private static final String COUNT_TX = "SELECT COUNT(*) FROM Transaction WHERE account_id = ?";

    @Test
    @DisplayName("TC-T01 deposit: balance increases and the transaction is recorded")
    void depositIncreasesBalance() throws SQLException {
        int account = createAccount(createCustomer(), "CHECKING", 100);

        int id = dao.makeTransaction(new Transaction(0, 50, account, LocalDate.now()));

        assertEquals(150, balanceOf(account), DELTA);
        Transaction saved = dao.findTransactionById(id);
        assertNotNull(saved);
        assertEquals(50, saved.getAmount(), DELTA);
        assertEquals(account, saved.getAccountId());
        assertEquals(LocalDate.now(), saved.getTransactionDate());
    }

    @Test
    @DisplayName("TC-T02 withdrawal: a negative amount decreases the balance")
    void withdrawalDecreasesBalance() throws SQLException {
        int account = createAccount(createCustomer(), "CHECKING", 100);

        dao.makeTransaction(new Transaction(0, -40, account, LocalDate.now()));

        assertEquals(60, balanceOf(account), DELTA);
        assertEquals(1, count(COUNT_TX, account));
    }

    @Test
    @DisplayName("TC-T03 overdraft: withdrawing more than the balance is rolled back")
    void overdraftRolledBack() throws SQLException {
        int account = createAccount(createCustomer(), "CHECKING", 100);

        assertThrows(SQLException.class,
            () -> dao.makeTransaction(new Transaction(0, -500, account, LocalDate.now())));

        assertEquals(100, balanceOf(account), DELTA);
        assertEquals(0, count(COUNT_TX, account), "no transaction row should be saved");
    }

    @Test
    @DisplayName("TC-T04 a transaction on an account that does not exist is rejected")
    void missingAccountRejected() throws SQLException {
        int missing = missingId("Account", "account_id");
        assertThrows(SQLException.class,
            () -> dao.makeTransaction(new Transaction(0, 10, missing, LocalDate.now())));
    }

    @Test
    @DisplayName("TC-T05 SELECT: looking up an unknown transaction id returns null")
    void findMissingTransaction() throws SQLException {
        assertNull(dao.findTransactionById(missingId("Transaction", "transaction_id")));
    }
}
