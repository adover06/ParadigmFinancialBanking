package com.pfb;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.pfb.dao.TransferDAO;
import com.pfb.model.Transfer;

/** fund transfers between accounts (commit / rollback). */
class TransferDAOTest extends DbTestBase {

    private final TransferDAO dao = new TransferDAO();
    private static final String COUNT_TRANSFERS = "SELECT COUNT(*) FROM Transfer WHERE sender_id = ?";

    private Transfer transfer(double amount, int from, int to) {
        return new Transfer(amount, LocalDate.now(), 0, from, to);
    }

    @Test
    @DisplayName("TC-X01 transfer: money moves from sender to receiver and a Transfer row is saved")
    void transferMovesMoney() throws SQLException {
        int customer = createCustomer();
        int from = createAccount(customer, "CHECKING", 500);
        int to = createAccount(createCustomer(), "SAVINGS", 100);

        int id = dao.makeTransfer(transfer(200, from, to));

        assertEquals(300, balanceOf(from), DELTA);
        assertEquals(300, balanceOf(to), DELTA);
        Transfer saved = dao.findTransferById(id);
        assertNotNull(saved);
        assertEquals(from, saved.getSenderId());
        assertEquals(to, saved.getReceiverId());
        assertEquals(200, saved.getAmount(), DELTA);
    }

    @Test
    @DisplayName("TC-X02 insufficient funds: transfer is rolled back and both balances are unchanged")
    void insufficientFundsRolledBack() throws SQLException {
        int from = createAccount(createCustomer(), "CHECKING", 50);
        int to = createAccount(createCustomer(), "SAVINGS", 100);

        assertThrows(SQLException.class, () -> dao.makeTransfer(transfer(75, from, to)));

        assertEquals(50, balanceOf(from), DELTA);
        assertEquals(100, balanceOf(to), DELTA);
        assertEquals(0, count(COUNT_TRANSFERS, from));
    }

    @Test
    @DisplayName("TC-X03 unknown receiver: transfer is rolled back so the sender is not debited")
    void unknownReceiverRolledBack() throws SQLException {
        int from = createAccount(createCustomer(), "CHECKING", 500);
        int missing = missingId("Account", "account_id");

        assertThrows(SQLException.class, () -> dao.makeTransfer(transfer(100, from, missing)));

        assertEquals(500, balanceOf(from), DELTA);
        assertEquals(0, count(COUNT_TRANSFERS, from));
    }

    @Test
    @DisplayName("TC-X04 zero or negative amounts are rejected (CHECK amount > 0) with no balance change")
    void nonPositiveAmountRejected() throws SQLException {
        int from = createAccount(createCustomer(), "CHECKING", 500);
        int to = createAccount(createCustomer(), "SAVINGS", 500);

        assertThrows(SQLException.class, () -> dao.makeTransfer(transfer(0, from, to)));
        assertThrows(SQLException.class, () -> dao.makeTransfer(transfer(-100, from, to)));

        assertEquals(500, balanceOf(from), DELTA);
        assertEquals(500, balanceOf(to), DELTA);
    }

    @Test
    @DisplayName("TC-X05 SELECT: looking up an unknown transfer id returns null")
    void findMissingTransfer() throws SQLException {
        assertNull(dao.findTransferById(missingId("Transfer", "transfer_id")));
    }
}
