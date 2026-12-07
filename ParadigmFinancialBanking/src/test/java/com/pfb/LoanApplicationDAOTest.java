package com.pfb;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.pfb.dao.LoanApplicationDAO;
import com.pfb.dao.LoanDAO;
import com.pfb.model.Loan;
import com.pfb.model.LoanApplication;

/**
 * Loan requests: customers apply, employees approve (creates a Loan) or reject (deletes).
 * A throwaway "master" account stands in for the bank's real master account.
 */
class LoanApplicationDAOTest extends DbTestBase {

    private final LoanApplicationDAO applications = new LoanApplicationDAO();
    private final LoanDAO loans = new LoanDAO();

    private int apply(int accountId, double amount) throws SQLException {
        return applications.addApplication(new LoanApplication(0, accountId, "HOME", amount, LocalDate.now()));
    }

    private int pendingCount(int accountId) throws SQLException {
        return count("SELECT COUNT(*) FROM LoanApplication WHERE account_id = ?", accountId);
    }

    @Test
    @DisplayName("TC-A01 INSERT/SELECT: a request is stored and listed for its customer and in the review queue")
    void applyAndList() throws SQLException {
        int customer = createCustomer();
        int account = createAccount(customer, "CHECKING", 100);

        int id = apply(account, 1_200);

        LoanApplication saved = applications.findApplicationById(id);
        assertNotNull(saved);
        assertEquals(account, saved.getAccountId());
        assertEquals("HOME", saved.getLoanType());
        assertEquals(1_200, saved.getAmount(), DELTA);
        assertEquals(LocalDate.now(), saved.getRequestDate());

        assertEquals(List.of(id), applications.findApplicationsByCustomerId(customer).stream()
            .map(LoanApplication::getApplicationId).toList());
        assertTrue(applications.findAllApplications().stream().anyMatch(a -> a.getApplicationId() == id));
        // requesting a loan does not move any money
        assertEquals(100, balanceOf(account), DELTA);
    }

    @Test
    @DisplayName("TC-A02 approve: funds move, a Loan is created with the approver, and the request is removed")
    void approveCreatesLoan() throws SQLException {
        int master = createAccount(createCustomer(), "MASTER", 10_000);
        int borrower = createAccount(createCustomer(), "CHECKING", 100);
        int officer = createEmployee("LOAN_OFFICER");
        int id = apply(borrower, 3_000);

        int loanId = applications.approveApplication(id, officer, 6.5, master);

        assertEquals(7_000, balanceOf(master), DELTA);
        assertEquals(3_100, balanceOf(borrower), DELTA);
        assertEquals(0, pendingCount(borrower));
        Loan loan = loans.findLoanById(loanId);
        assertNotNull(loan);
        assertEquals(borrower, loan.getAccountId());
        assertEquals(officer, loan.getProcessorId());
        assertEquals("HOME", loan.getLoanType());
        assertEquals(3_000, loan.getAmount(), DELTA);
        assertEquals(6.5, loan.getInterestRate(), DELTA);
    }

    @Test
    @DisplayName("TC-A03 approve: master account without enough funds rolls back and the request stays pending")
    void approveRollsBack() throws SQLException {
        int master = createAccount(createCustomer(), "MASTER", 500);
        int borrower = createAccount(createCustomer(), "CHECKING", 100);
        int officer = createEmployee("MANAGER");
        int id = apply(borrower, 5_000);

        assertThrows(SQLException.class, () -> applications.approveApplication(id, officer, 5, master));

        assertEquals(500, balanceOf(master), DELTA);
        assertEquals(100, balanceOf(borrower), DELTA);
        assertEquals(1, pendingCount(borrower));
        assertEquals(0, count("SELECT COUNT(*) FROM Loan WHERE account_id = ?", borrower));
    }

    @Test
    @DisplayName("TC-A04 approve: a request can only be approved once")
    void cannotApproveTwice() throws SQLException {
        int master = createAccount(createCustomer(), "MASTER", 10_000);
        int borrower = createAccount(createCustomer(), "CHECKING", 0);
        int officer = createEmployee("LOAN_OFFICER");
        int id = apply(borrower, 1_000);

        applications.approveApplication(id, officer, 5, master);
        assertThrows(SQLException.class, () -> applications.approveApplication(id, officer, 5, master));

        assertEquals(9_000, balanceOf(master), DELTA);
        assertEquals(1, count("SELECT COUNT(*) FROM Loan WHERE account_id = ?", borrower));
    }

    @Test
    @DisplayName("TC-A05 DELETE: rejecting/cancelling removes the request without moving money")
    void rejectDeletes() throws SQLException {
        int borrower = createAccount(createCustomer(), "CHECKING", 100);
        int id = apply(borrower, 1_000);

        assertTrue(applications.deleteApplication(id));

        assertNull(applications.findApplicationById(id));
        assertEquals(100, balanceOf(borrower), DELTA);
        assertFalse(applications.deleteApplication(id), "deleting again reports nothing was removed");
    }
}
