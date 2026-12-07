package com.pfb;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.pfb.dao.EmployeeDAO;
import com.pfb.dao.LoanDAO;
import com.pfb.model.Employee;
import com.pfb.model.Loan;

/**
 * employees and loan granting.
 * A throwaway "master" account stands in for the bank's real master account.
 */
class LoanDAOTest extends DbTestBase {

    private final LoanDAO loans = new LoanDAO();
    private final EmployeeDAO employees = new EmployeeDAO();

    private Loan loan(int accountId, int processorId, double amount) {
        return new Loan(0, 4.5, "AUTO", accountId, processorId, LocalDate.now(), amount);
    }

    @Test
    @DisplayName("TC-L01 SELECT: employee profile can be looked up; unknown id returns null")
    void findEmployee() throws SQLException {
        int id = createEmployee("TELLER");

        Employee e = employees.findEmployeeById(id);
        assertNotNull(e);
        assertEquals("TELLER", e.getPosition());
        assertEquals(LocalDate.of(2024, 1, 1), e.getHireDate());
        assertNull(employees.findEmployeeById(missingId("Employee", "employee_id")));
    }

    @Test
    @DisplayName("TC-L02 authorization: only LOAN_OFFICER and MANAGER may approve loans")
    void onlyOfficersAndManagersApprove() throws SQLException {
        assertTrue(employees.canApproveLoans(createEmployee("LOAN_OFFICER")));
        assertTrue(employees.canApproveLoans(createEmployee("MANAGER")));
        assertFalse(employees.canApproveLoans(createEmployee("TELLER")));
        assertFalse(employees.canApproveLoans(missingId("Employee", "employee_id")));
    }

    @Test
    @DisplayName("TC-L03 grant: funds move from master to borrower and the Loan row records the processor")
    void grantLoanMovesFunds() throws SQLException {
        int master = createAccount(createCustomer(), "MASTER", 10_000);
        int borrower = createAccount(createCustomer(), "CHECKING", 100);
        int officer = createEmployee("LOAN_OFFICER");

        int id = loans.grantLoan(loan(borrower, officer, 2_500), master);

        assertEquals(7_500, balanceOf(master), DELTA);
        assertEquals(2_600, balanceOf(borrower), DELTA);
        Loan saved = loans.findLoanById(id);
        assertNotNull(saved);
        assertEquals(borrower, saved.getAccountId());
        assertEquals(officer, saved.getProcessorId());
        assertEquals("Test Employee", saved.getProcessorName());
        assertEquals(2_500, saved.getAmount(), DELTA);
        assertEquals(4.5, saved.getInterestRate(), DELTA);
        assertEquals("AUTO", saved.getLoanType());
        // nothing paid yet: the whole amount plus 4.5% interest is owed
        assertEquals(0, saved.getAmountPaid(), DELTA);
        assertEquals(2_612.50, saved.getRemainingBalance(), DELTA);
    }

    @Test
    @DisplayName("TC-L04 grant: master account without enough funds rolls the whole loan back")
    void insufficientMasterFundsRolledBack() throws SQLException {
        int master = createAccount(createCustomer(), "MASTER", 1_000);
        int borrower = createAccount(createCustomer(), "CHECKING", 100);
        int officer = createEmployee("MANAGER");

        assertThrows(SQLException.class, () -> loans.grantLoan(loan(borrower, officer, 5_000), master));

        assertEquals(1_000, balanceOf(master), DELTA);
        assertEquals(100, balanceOf(borrower), DELTA);
        assertEquals(0, count("SELECT COUNT(*) FROM Loan WHERE account_id = ?", borrower));
    }

    @Test
    @DisplayName("TC-L05 grant: unknown borrower account rolls back so the master is not debited")
    void unknownBorrowerRolledBack() throws SQLException {
        int master = createAccount(createCustomer(), "MASTER", 10_000);
        int officer = createEmployee("LOAN_OFFICER");
        int missing = missingId("Account", "account_id");

        assertThrows(SQLException.class, () -> loans.grantLoan(loan(missing, officer, 500), master));

        assertEquals(10_000, balanceOf(master), DELTA);
    }

    @Test
    @DisplayName("TC-L06 SELECT: loans can be listed per customer and per processing employee")
    void listLoans() throws SQLException {
        int master = createAccount(createCustomer(), "MASTER", 10_000);
        int customer = createCustomer();
        int checking = createAccount(customer, "CHECKING", 0);
        int savings = createAccount(customer, "SAVINGS", 0);
        int officer = createEmployee("LOAN_OFFICER");

        int first = loans.grantLoan(loan(checking, officer, 1_000), master);
        int second = loans.grantLoan(loan(savings, officer, 2_000), master);

        List<Loan> byCustomer = loans.findLoansByCustomerId(customer);
        assertEquals(List.of(first, second), byCustomer.stream().map(Loan::getLoanId).toList());
        assertTrue(byCustomer.stream().allMatch(l -> "Test Employee".equals(l.getProcessorName())));

        List<Loan> byOfficer = loans.findLoansByProcessorId(officer);
        assertEquals(List.of(first, second), byOfficer.stream().map(Loan::getLoanId).toList());
    }

    @Test
    @DisplayName("TC-L07 SELECT: looking up an unknown loan id returns null")
    void findMissingLoan() throws SQLException {
        assertNull(loans.findLoanById(missingId("Loan", "loan_id")));
    }
}
