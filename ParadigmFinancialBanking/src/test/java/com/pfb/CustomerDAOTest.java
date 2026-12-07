package com.pfb;

import static org.junit.jupiter.api.Assertions.*;

import java.sql.SQLException;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.pfb.dao.CustomerDAO;
import com.pfb.model.Customer;

/** customer profile create / read / update / delete. */
class CustomerDAOTest extends DbTestBase {

    private final CustomerDAO dao = new CustomerDAO();

    private Customer newCustomer(String email) {
        return new Customer(0, "Jordan Lee", "100 Main St", email, LocalDate.of(1995, 6, 15), "555-1234");
    }

    @Test
    @DisplayName("TC-C01 INSERT: registering a customer returns a new id and stores every field")
    void addCustomerStoresAllFields() throws SQLException {
        String email = uniqueEmail();
        int id = dao.addCustomer(newCustomer(email));
        trackCustomer(id);

        assertTrue(id > 0);
        Customer saved = dao.findCustomerById(id);
        assertNotNull(saved);
        assertEquals("Jordan Lee", saved.getName());
        assertEquals("100 Main St", saved.getAddress());
        assertEquals(email, saved.getEmail());
        assertEquals("555-1234", saved.getPhoneNumber());
        assertEquals(LocalDate.of(1995, 6, 15), saved.getDob());
    }

    @Test
    @DisplayName("TC-C02 INSERT: duplicate email is rejected by the UNIQUE constraint")
    void duplicateEmailRejected() throws SQLException {
        String email = uniqueEmail();
        trackCustomer(dao.addCustomer(newCustomer(email)));

        assertThrows(SQLException.class, () -> dao.addCustomer(newCustomer(email)));
    }

    @Test
    @DisplayName("TC-C03 SELECT: looking up a customer id that does not exist returns null")
    void findMissingCustomerReturnsNull() throws SQLException {
        assertNull(dao.findCustomerById(missingId("Customer", "customer_id")));
    }

    @Test
    @DisplayName("TC-C04 UPDATE: editing a profile changes the stored values")
    void updateCustomerChangesValues() throws SQLException {
        int id = createCustomer();
        String newEmail = uniqueEmail();

        boolean ok = dao.updateCustomer(new Customer(id, "Jordan Lee-Smith", "200 Oak Ave", newEmail,
            LocalDate.of(1995, 6, 16), "555-4321"));

        assertTrue(ok);
        Customer updated = dao.findCustomerById(id);
        assertEquals("Jordan Lee-Smith", updated.getName());
        assertEquals("200 Oak Ave", updated.getAddress());
        assertEquals(newEmail, updated.getEmail());
        assertEquals("555-4321", updated.getPhoneNumber());
        assertEquals(LocalDate.of(1995, 6, 16), updated.getDob());
    }

    @Test
    @DisplayName("TC-C05 UPDATE: updating a customer that does not exist returns false")
    void updateMissingCustomerReturnsFalse() throws SQLException {
        int missing = missingId("Customer", "customer_id");
        assertFalse(dao.updateCustomer(new Customer(missing, "Nobody", "Nowhere", uniqueEmail(),
            LocalDate.of(2000, 1, 1), "555-0000")));
    }

    @Test
    @DisplayName("TC-C06 DELETE: deleting a customer with no accounts removes the row")
    void deleteCustomerRemovesRow() throws SQLException {
        int id = createCustomer();

        assertTrue(dao.deleteCustomer(id));
        assertNull(dao.findCustomerById(id));
    }

    @Test
    @DisplayName("TC-C07 DELETE: a customer who still owns accounts cannot be deleted (foreign key)")
    void deleteCustomerWithAccountsBlocked() throws SQLException {
        int id = createCustomer();
        createAccount(id, "CHECKING", 50);

        assertFalse(dao.deleteCustomer(id));
        assertNotNull(dao.findCustomerById(id), "customer must still exist");
    }

    @Test
    @DisplayName("TC-C08 DELETE: deleting a customer id that does not exist returns false")
    void deleteMissingCustomerReturnsFalse() throws SQLException {
        assertFalse(dao.deleteCustomer(missingId("Customer", "customer_id")));
    }
}
