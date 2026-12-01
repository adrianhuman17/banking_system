package bank.dao;

import bank.model.CompanyCustomer;
import bank.model.Customer;
import bank.model.IndividualCustomer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public void insert(Connection conn, Customer c) throws SQLException {
        String sql = "INSERT INTO customers (customer_id, customer_type, address, username, password_hash, "
                + "first_name, surname, omang_number, employer_name, employer_address, "
                + "company_name, registration_number, contact_person) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCustomerId());
            ps.setString(3, c.getAddress());
            ps.setString(4, c.getUsername());
            ps.setString(5, c.getPasswordHash());
            if (c instanceof IndividualCustomer p) {
                ps.setString(2, "INDIVIDUAL");
                ps.setString(6, p.getFirstName());
                ps.setString(7, p.getSurname());
                ps.setString(8, p.getOmangNumber());
                ps.setString(9, p.getEmployerName());
                ps.setString(10, p.getEmployerAddress());
                ps.setString(11, null);
                ps.setString(12, null);
                ps.setString(13, null);
            } else if (c instanceof CompanyCustomer co) {
                ps.setString(2, "COMPANY");
                ps.setString(6, null);
                ps.setString(7, null);
                ps.setString(8, null);
                ps.setString(9, null);
                ps.setString(10, null);
                ps.setString(11, co.getCompanyName());
                ps.setString(12, co.getRegistrationNumber());
                ps.setString(13, co.getContactPerson());
            } else {
                throw new IllegalArgumentException("Unknown customer type");
            }
            ps.executeUpdate();
        }
    }

    public List<Customer> findAll(Connection conn) throws SQLException {
        List<Customer> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM customers ORDER BY customer_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(read(rs));
            }
        }
        return list;
    }

    public Customer findById(Connection conn, String customerId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM customers WHERE customer_id = ?")) {
            ps.setString(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? read(rs) : null;
            }
        }
    }

    public void update(Connection conn, Customer c) throws SQLException {
        String sql = "UPDATE customers SET address = ?, password_hash = ?, employer_name = ?, "
                + "employer_address = ? WHERE customer_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getAddress());
            ps.setString(2, c.getPasswordHash());
            if (c instanceof IndividualCustomer p) {
                ps.setString(3, p.getEmployerName());
                ps.setString(4, p.getEmployerAddress());
            } else {
                ps.setString(3, null);
                ps.setString(4, null);
            }
            ps.setString(5, c.getCustomerId());
            ps.executeUpdate();
        }
    }

    public void delete(Connection conn, String customerId) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM customers WHERE customer_id = ?")) {
            ps.setString(1, customerId);
            ps.executeUpdate();
        }
    }

    private Customer read(ResultSet rs) throws SQLException {
        Customer c;
        if ("INDIVIDUAL".equals(rs.getString("customer_type"))) {
            IndividualCustomer p = new IndividualCustomer(rs.getString("customer_id"),
                    rs.getString("first_name"), rs.getString("surname"), rs.getString("address"),
                    rs.getString("omang_number"), rs.getString("username"), "temporary");
            String employer = rs.getString("employer_name");
            if (employer != null) {
                p.setEmployer(employer, rs.getString("employer_address"));
            }
            c = p;
        } else {
            c = new CompanyCustomer(rs.getString("customer_id"), rs.getString("company_name"),
                    rs.getString("registration_number"), rs.getString("address"),
                    rs.getString("contact_person"), rs.getString("username"), "temporary");
        }
        c.restorePasswordHash(rs.getString("password_hash"));
        return c;
    }
}