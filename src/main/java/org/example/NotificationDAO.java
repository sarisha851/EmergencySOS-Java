
package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public void addNotification(int alertId, int contactId,
                                String message, String status)
            throws SQLException {

        String sql = "INSERT INTO notifications " +
                "(alert_id, contact_id, message, notification_status) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, alertId);
            ps.setInt(2, contactId);
            ps.setString(3, message);
            ps.setString(4, status);

            ps.executeUpdate();
        }
    }

    public void showNotificationHistory() throws SQLException {

        String sql = "SELECT n.notification_id, n.alert_id, " +
                "c.name, c.phone, n.message, n.notification_status " +
                "FROM notifications n " +
                "JOIN emergency_contacts c ON n.contact_id=c.contact_id " +
                "ORDER BY n.notification_id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println(
                        "\nNotification ID: " +
                                rs.getInt("notification_id") +
                                "\nAlert ID: " + rs.getInt("alert_id") +
                                "\nContact: " + rs.getString("name") +
                                "\nPhone: " + rs.getString("phone") +
                                "\nMessage: " + rs.getString("message") +
                                "\nStatus: " + rs.getString("notification_status")
                );
            }

            if (!found) {
                System.out.println("No notification records found.");
            }
        }
    }
}
