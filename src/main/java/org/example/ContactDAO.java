
package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContactDAO {

    public void addContact(Contact contact) throws SQLException {

        String sql = "INSERT INTO emergency_contacts " +
                "(name, phone, relationship) VALUES (?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, contact.getName());
            ps.setString(2, contact.getPhone());
            ps.setString(3, contact.getRelationship());

            ps.executeUpdate();
        }
    }

    public List<Contact> getAllContacts() throws SQLException {

        List<Contact> contacts = new ArrayList<>();

        String sql = "SELECT * FROM emergency_contacts ORDER BY contact_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                contacts.add(new Contact(
                        rs.getInt("contact_id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("relationship")
                ));
            }
        }

        return contacts;
    }

    public boolean updateContact(Contact contact) throws SQLException {

        String sql = "UPDATE emergency_contacts " +
                "SET name=?, phone=?, relationship=? " +
                "WHERE contact_id=?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, contact.getName());
            ps.setString(2, contact.getPhone());
            ps.setString(3, contact.getRelationship());
            ps.setInt(4, contact.getContactId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteContact(int id) throws SQLException {

        String sql = "DELETE FROM emergency_contacts WHERE contact_id=?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
