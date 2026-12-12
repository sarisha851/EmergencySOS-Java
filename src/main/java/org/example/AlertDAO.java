
package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlertDAO {

    public int createAlert(SOSAlert alert) throws SQLException {

        String sql = "INSERT INTO sos_alerts " +
                "(location, description, severity, status) " +
                "VALUES (?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, alert.getLocation());
            ps.setString(2, alert.getDescription());
            ps.setString(3, alert.getSeverity().name());
            ps.setString(4, "ACTIVE");

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        throw new SQLException("Alert creation failed.");
    }

    public List<SOSAlert> getAllAlerts() throws SQLException {

        List<SOSAlert> alerts = new ArrayList<>();

        String sql = "SELECT * FROM sos_alerts ORDER BY alert_time DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                alerts.add(new SOSAlert(
                        rs.getInt("alert_id"),
                        rs.getString("location"),
                        rs.getString("description"),
                        Severity.fromString(rs.getString("severity")),
                        rs.getString("status"),
                        rs.getTimestamp("alert_time").toLocalDateTime()
                ));
            }
        }

        return alerts;
    }

    public boolean updateStatus(int id, String status)
            throws SQLException {

        String sql = "UPDATE sos_alerts SET status=? WHERE alert_id=?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        }
    }
}
