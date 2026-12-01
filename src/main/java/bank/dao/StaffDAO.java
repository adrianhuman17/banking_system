package bank.dao;

import bank.model.BankStaff;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StaffDAO {

    public void insert(Connection conn, BankStaff s) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO staff (staff_id, name, username, password_hash) VALUES (?,?,?,?)")) {
            ps.setString(1, s.getStaffId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getUsername());
            ps.setString(4, s.getPasswordHash());
            ps.executeUpdate();
        }
    }

    public List<BankStaff> findAll(Connection conn) throws SQLException {
        List<BankStaff> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM staff ORDER BY staff_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                BankStaff s = new BankStaff(rs.getString("staff_id"), rs.getString("name"),
                        rs.getString("username"), "temporary");
                s.restorePasswordHash(rs.getString("password_hash"));
                list.add(s);
            }
        }
        return list;
    }
}