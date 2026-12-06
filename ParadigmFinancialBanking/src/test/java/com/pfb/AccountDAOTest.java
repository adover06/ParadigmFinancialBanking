package com.pfb;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.pfb.dao.AccountDAO;
import com.pfb.model.Account;

/** opening and viewing bank accounts. */
class AccountDAOTest extends DbTestBase {

    private final AccountDAO dao = new AccountDAO();

    @Test
    @DisplayName("TC-A01 INSERT: opening an account for a customer starts with a zero balance")
    void openAccount() throws SQLException {
        int customer = createCustomer();

        int id = dao.addAccount(new Account(0, customer, "SAVINGS", 0));
        trackAccount(id);

        Account saved = dao.findAccountById(id);
        assertNotNull(saved);
        assertEquals(customer, saved.getCustomerId());
        assertEquals("SAVINGS", saved.getAccountType());
        assertEquals(0.0, saved.getBalance(), DELTA);
    }

    @Test
    @DisplayName("TC-A02 INSERT: an account cannot be opened for a customer that does not exist")
    void openAccountForMissingCustomerFails() throws SQLException {
        int missing = missingId("Customer", "customer_id");
        assertThrows(SQLException.class, () -> dao.addAccount(new Account(0, missing, "CHECKING", 0)));
    }

    @Test
    @DisplayName("TC-A03 INSERT: an account cannot be created with a negative balance (CHECK)")
    void negativeOpeningBalanceRejected() throws SQLException {
        int customer = createCustomer();
        assertThrows(SQLException.class, () -> dao.addAccount(new Account(0, customer, "CHECKING", -10)));
    }

    @Test
    @DisplayName("TC-A04 SELECT: listing a customer's accounts returns exactly their accounts")
    void listAccountsForCustomer() throws SQLException {
        int customer = createCustomer();
        int other = createCustomer();
        int checking = createAccount(customer, "CHECKING", 100);
        int savings = createAccount(customer, "SAVINGS", 250);
        createAccount(other, "CHECKING", 999);

        List<Account> accounts = dao.findAccountsByCustomerId(customer);

        assertEquals(2, accounts.size());
        assertTrue(accounts.stream().anyMatch(a -> a.getAccountId() == checking && a.getBalance() == 100));
        assertTrue(accounts.stream().anyMatch(a -> a.getAccountId() == savings && a.getBalance() == 250));
    }

    @Test
    @DisplayName("TC-A05 SELECT: unknown account returns null; customer with no accounts gets an empty list")
    void missingAccountAndEmptyList() throws SQLException {
        assertNull(dao.findAccountById(missingId("Account", "account_id")));
        assertTrue(dao.findAccountsByCustomerId(createCustomer()).isEmpty());
    }
}
