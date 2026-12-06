package com.pfb;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.pfb.dao.LoanDAO;
import com.pfb.dao.LoanPaymentDAO;
import com.pfb.model.Loan;
import com.pfb.model.LoanPayment;

/** paying back a loan from a customer account into the master account. */
class LoanPaymentDAOTest extends DbTestBase {

    private final LoanPaymentDAO payments = new LoanPaymentDAO();
    private static final String COUNT_PAYMENTS = "SELECT COUNT(*) FROM LoanPayment WHERE loan_id = ?";

    private int master;
    private int borrower;
    private int loanId;

    /** Master starts at 10,000; a 1,000 loan is granted so borrower = 1,000 and master = 9,000. */
    @BeforeEach
    void grantLoan() throws SQLException {
        master = createAccount(createCustomer(), "MASTER", 10_000);
        borrower = createAccount(createCustomer(), "CHECKING", 0);
        int officer = createEmployee("LOAN_OFFICER");
        loanId = new LoanDAO().grantLoan(
            new Loan(0, 5.0, "PERSONAL", borrower, officer, LocalDate.now(), 1_000), master);
    }

    private LoanPayment payment(int loan, double amount) {
        return new LoanPayment(0, loan, LocalDate.now(), amount);
    }

    @Test
    @DisplayName("TC-P01 payment: borrower is debited, master is credited, payment is recorded")
    void paymentMovesMoney() throws SQLException {
        int id = payments.makePayment(payment(loanId, 250), borrower, master);

        assertEquals(750, balanceOf(borrower), DELTA);
        assertEquals(9_250, balanceOf(master), DELTA);
        LoanPayment saved = payments.findLoanPaymentById(id);
        assertNotNull(saved);
        assertEquals(loanId, saved.getLoanId());
        assertEquals(250, saved.getAmount(), DELTA);
        assertEquals(LocalDate.now(), saved.getPaymentDate());
    }

    @Test
    @DisplayName("TC-P02 payment larger than the paying account's balance is rolled back")
    void insufficientFundsRolledBack() throws SQLException {
        assertThrows(SQLException.class, () -> payments.makePayment(payment(loanId, 5_000), borrower, master));

        assertEquals(1_000, balanceOf(borrower), DELTA);
        assertEquals(9_000, balanceOf(master), DELTA);
        assertEquals(0, count(COUNT_PAYMENTS, loanId));
    }

    @Test
    @DisplayName("TC-P03 payment towards a loan that does not exist is rolled back")
    void unknownLoanRolledBack() throws SQLException {
        int missingLoan = missingId("Loan", "loan_id");

        assertThrows(SQLException.class, () -> payments.makePayment(payment(missingLoan, 100), borrower, master));

        assertEquals(1_000, balanceOf(borrower), DELTA);
        assertEquals(9_000, balanceOf(master), DELTA);
    }

    @Test
    @DisplayName("TC-P04 zero or negative payment amounts are rejected with no balance change")
    void nonPositiveAmountRejected() throws SQLException {
        assertThrows(SQLException.class, () -> payments.makePayment(payment(loanId, 0), borrower, master));
        assertThrows(SQLException.class, () -> payments.makePayment(payment(loanId, -50), borrower, master));

        assertEquals(1_000, balanceOf(borrower), DELTA);
        assertEquals(9_000, balanceOf(master), DELTA);
        assertNull(payments.findLoanPaymentById(missingId("LoanPayment", "payment_id")));
    }
}
