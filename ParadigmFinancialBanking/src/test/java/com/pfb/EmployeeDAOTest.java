package com.pfb;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.pfb.dao.EmployeeDAO;
import com.pfb.dao.LoanDAO;
import com.pfb.model.Employee;
import com.pfb.model.Loan;

/** employee account create / delete. */
class EmployeeDAOTest extends DbTestBase {

    private final EmployeeDAO dao = new EmployeeDAO();
    private final LoanDAO loans = new LoanDAO();

    private Employee newEmployee(String email, String position) {
        return new Employee(0, "Casey Park", email, "555-4321", position, LocalDate.of(2026, 12, 7));
    }

    @Test
    @DisplayName("TC-E01 INSERT: creating an employee returns a new id and stores every field")
    void addEmployeeStoresAllFields() throws SQLException {
        String email = uniqueEmail();
        int id = dao.addEmployee(newEmployee(email, "LOAN_OFFICER"));
        trackEmployee(id);

        assertTrue(id > 0);
        Employee saved = dao.findEmployeeById(id);
        assertNotNull(saved);
        assertEquals("Casey Park", saved.getName());
        assertEquals(email, saved.getEmail());
        assertEquals("555-4321", saved.getPhoneNumber());
        assertEquals("LOAN_OFFICER", saved.getPosition());
        assertEquals(LocalDate.of(2026, 12, 7), saved.getHireDate());
    }

    @Test
    @DisplayName("TC-E02 INSERT: duplicate email and unknown position are rejected")
    void invalidEmployeesRejected() throws SQLException {
        String email = uniqueEmail();
        trackEmployee(dao.addEmployee(newEmployee(email, "TELLER")));

        assertThrows(SQLException.class, () -> dao.addEmployee(newEmployee(email, "TELLER")));
        assertThrows(SQLException.class, () -> dao.addEmployee(newEmployee(uniqueEmail(), "JANITOR")));
    }

    @Test
    @DisplayName("TC-E03 DELETE: deleting an employee removes them; deleting a missing id returns false")
    void deleteEmployee() throws SQLException {
        int id = createEmployee("TELLER");

        assertTrue(dao.deleteEmployee(id));
        assertNull(dao.findEmployeeById(id));
        assertFalse(dao.deleteEmployee(id));
    }

    @Test
    @DisplayName("TC-E04 DELETE: loans the employee approved are kept with no processor")
    void deleteEmployeeKeepsLoans() throws SQLException {
        int master = createAccount(createCustomer(), "MASTER", 10_000);
        int borrower = createAccount(createCustomer(), "CHECKING", 0);
        int officer = createEmployee("LOAN_OFFICER");
        int loanId = loans.grantLoan(new Loan(0, 5, "PERSONAL", borrower, officer, LocalDate.now(), 1_000), master);

        assertTrue(dao.deleteEmployee(officer));

        Loan saved = loans.findLoanById(loanId);
        assertNotNull(saved);
        assertNull(saved.getProcessorName());
        assertEquals(0, count("SELECT COUNT(*) FROM Loan WHERE loan_id = ? AND processor_id IS NOT NULL", loanId));
    }
}
