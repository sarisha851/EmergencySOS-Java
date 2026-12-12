
package org.example;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;
import java.io.FileWriter;
import java.io.IOException;

public class Main {

    private static final Scanner sc = new Scanner(System.in);

    private static final ContactDAO contactDAO = new ContactDAO();
    private static final AlertDAO alertDAO = new AlertDAO();
    private static final NotificationDAO notificationDAO =
            new NotificationDAO();

    public static void main(String[] args) {

        try {
            DatabaseConnection.getConnection().close();

            System.out.println("====================================");
            System.out.println("       EMERGENCY SOS SYSTEM");
            System.out.println("====================================");

            runApplication();

        } catch (SQLException e) {
            System.out.println("Database connection failed: "
                    + e.getMessage());
            System.out.println("Check MySQL, database name and password.");
        }
    }

    private static void runApplication() {

        int choice = 0;

        do {
            try {
                System.out.println("\n========== MAIN MENU ==========");
                System.out.println("1. Register Emergency Contact");
                System.out.println("2. View Registered Contacts");
                System.out.println("3. Update Emergency Contact");
                System.out.println("4. Delete Emergency Contact");
                System.out.println("5. Create SOS Alert");
                System.out.println("6. View Alert History");
                System.out.println("7. Prioritize Active Alerts");
                System.out.println("8. Resolve SOS Alert");
                System.out.println("9. Cancel SOS Alert");
                System.out.println("10. View Notification History");
                System.out.println("11. Generate Summary Report");
                System.out.println("12. Export Alerts to CSV");
                System.out.println("13. Exit");

                choice = readInt("Enter your choice: ");

                switch (choice) {

                    case 1:
                        registerContact();
                        break;

                    case 2:
                        viewContacts();
                        break;

                    case 3:
                        updateContact();
                        break;

                    case 4:
                        deleteContact();
                        break;

                    case 5:
                        createSOSAlert();
                        break;

                    case 6:
                        viewAlertHistory();
                        break;

                    case 7:
                        prioritizeAlerts();
                        break;

                    case 8:
                        changeAlertStatus("RESOLVED");
                        break;

                    case 9:
                        changeAlertStatus("CANCELLED");
                        break;

                    case 10:
                        notificationDAO.showNotificationHistory();
                        break;

                    case 11:
                        generateSummaryReport();
                        break;

                    case 12:
                        exportCSV();
                        break;

                    case 13:
                        System.out.println("Exiting Emergency SOS System.");
                        break;

                    default:
                        System.out.println("Invalid menu choice.");
                }

            } catch (SQLException e) {
                System.out.println("Database Error: " + e.getMessage());

            } catch (InputValidationException e) {
                System.out.println("Input Error: " + e.getMessage());

            } catch (Exception e) {
                System.out.println("Unexpected Error: " + e.getMessage());
            }

        } while (choice != 13);
    }

    // 1. Register Contact

    private static void registerContact()
            throws SQLException, InputValidationException {

        System.out.println("\n--- REGISTER CONTACT ---");

        String name = readRequired("Enter name: ");
        String phone = readRequired("Enter phone number: ");
        String relationship = readRequired("Enter relationship: ");

        validateContact(name, phone, relationship);

        Contact contact = new Contact(name, phone, relationship);

        contactDAO.addContact(contact);

        System.out.println("Contact registered successfully!");
    }

    // 2. View Contacts

    private static void viewContacts() throws SQLException {

        System.out.println("\n--- REGISTERED CONTACTS ---");

        List<Contact> contacts = contactDAO.getAllContacts();

        if (contacts.isEmpty()) {
            System.out.println("No contacts registered.");
            return;
        }

        contacts.forEach(System.out::println);
    }

    // 3. Update Contact

    private static void updateContact()
            throws SQLException, InputValidationException {

        System.out.println("\n--- UPDATE CONTACT ---");

        viewContacts();

        int id = readInt("Enter contact ID to update: ");

        String name = readRequired("Enter new name: ");
        String phone = readRequired("Enter new phone: ");
        String relationship = readRequired("Enter new relationship: ");

        validateContact(name, phone, relationship);

        Contact contact = new Contact(id, name, phone, relationship);

        if (contactDAO.updateContact(contact)) {
            System.out.println("Contact updated successfully!");
        } else {
            System.out.println("Contact ID not found.");
        }
    }

    // 4. Delete Contact

    private static void deleteContact() throws SQLException {

        System.out.println("\n--- DELETE CONTACT ---");

        viewContacts();

        int id = readInt("Enter contact ID to delete: ");

        if (contactDAO.deleteContact(id)) {
            System.out.println("Contact deleted successfully!");
        } else {
            System.out.println("Contact not found.");
        }
    }

    // 5. Create SOS Alert

    private static void createSOSAlert()
            throws SQLException, InputValidationException {

        System.out.println("\n--- CREATE SOS ALERT ---");

        String location = readRequired("Enter location: ");
        String description = readRequired("Enter description: ");

        System.out.println("Select Severity:");
        System.out.println("1. CRITICAL");
        System.out.println("2. HIGH");
        System.out.println("3. MEDIUM");
        System.out.println("4. LOW");

        int severityChoice = readInt("Enter severity: ");

        if (severityChoice < 1 || severityChoice > 4) {
            throw new InputValidationException(
                    "Select severity between 1 and 4.");
        }

        Severity severity = switch (severityChoice) {
            case 1 -> Severity.CRITICAL;
            case 2 -> Severity.HIGH;
            case 3 -> Severity.MEDIUM;
            default -> Severity.LOW;
        };

        SOSAlert alert = new SOSAlert(
                location, description, severity);

        int alertId = alertDAO.createAlert(alert);

        System.out.println("SOS Alert created successfully!");
        System.out.println("Generated Alert ID: " + alertId);

        sendNotifications(alertId, location, severity);
    }

    // 6. Simulated Notifications using Multithreading

    private static void sendNotifications(
            int alertId, String location, Severity severity)
            throws SQLException {

        List<Contact> contacts = contactDAO.getAllContacts();

        if (contacts.isEmpty()) {
            System.out.println("No registered contacts to notify.");
            return;
        }

        System.out.println("\n--- SENDING SIMULATED NOTIFICATIONS ---");

        List<Thread> threads = new ArrayList<>();

        for (Contact contact : contacts) {

            Thread thread = new Thread(() -> {

                String message = "EMERGENCY ALERT! Location: "
                        + location + ", Severity: " + severity;

                try {
                    System.out.println(
                            "Sending notification to "
                                    + contact.getName()
                                    + " (" + contact.getPhone() + ")");

                    notificationDAO.addNotification(
                            alertId,
                            contact.getContactId(),
                            message,
                            "SIMULATED"
                    );

                    System.out.println(
                            "Notification simulated for "
                                    + contact.getName());

                } catch (SQLException e) {
                    System.out.println(
                            "Notification failed for "
                                    + contact.getName()
                                    + ": " + e.getMessage());
                }
            });

            threads.add(thread);
            thread.start();
        }

        // Wait for all notification threads

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Notification waiting interrupted.");
                return;
            }
        }

        System.out.println("Notification processing completed.");
    }

    // 7. View Alert History

    private static void viewAlertHistory() throws SQLException {

        System.out.println("\n--- ALERT HISTORY ---");

        List<SOSAlert> alerts = alertDAO.getAllAlerts();

        if (alerts.isEmpty()) {
            System.out.println("No alerts found.");
            return;
        }

        alerts.forEach(System.out::println);
    }

    // 8. PriorityQueue

    private static void prioritizeAlerts() throws SQLException {

        System.out.println("\n--- PRIORITY BASED ALERTS ---");

        PriorityQueue<SOSAlert> queue = new PriorityQueue<>(
                Comparator.comparingInt(
                                (SOSAlert a) ->
                                        a.getSeverity().getPriority())
                        .thenComparing(SOSAlert::getAlertTime)
        );

        List<SOSAlert> alerts = alertDAO.getAllAlerts();

        for (SOSAlert alert : alerts) {
            if ("ACTIVE".equalsIgnoreCase(alert.getStatus())) {
                queue.offer(alert);
            }
        }

        if (queue.isEmpty()) {
            System.out.println("No active alerts.");
            return;
        }

        while (!queue.isEmpty()) {
            SOSAlert alert = queue.poll();

            System.out.println(
                    "Alert ID: " + alert.getAlertId()
                            + " | Severity: " + alert.getSeverity()
                            + " | Location: " + alert.getLocation());
        }
    }

    // 9. Resolve / Cancel Alert

    private static void changeAlertStatus(String status)
            throws SQLException {

        System.out.println("\n--- " + status + " ALERT ---");

        viewAlertHistory();

        int id = readInt("Enter alert ID: ");

        List<SOSAlert> alerts = alertDAO.getAllAlerts();

        boolean active = alerts.stream()
                .anyMatch(a -> a.getAlertId() == id
                        && "ACTIVE".equalsIgnoreCase(a.getStatus()));

        if (!active) {
            System.out.println("Active alert not found.");
            return;
        }

        if (alertDAO.updateStatus(id, status)) {
            System.out.println("Alert " + status.toLowerCase()
                    + " successfully!");
        } else {
            System.out.println("Unable to update alert.");
        }
    }

    // 10. Stream API Summary Report

    private static void generateSummaryReport()
            throws SQLException {

        System.out.println("\n--- EMERGENCY SOS SUMMARY REPORT ---");

        List<SOSAlert> alerts = alertDAO.getAllAlerts();

        long total = alerts.stream().count();

        long active = alerts.stream()
                .filter(a -> a.getStatus().equalsIgnoreCase("ACTIVE"))
                .count();

        long resolved = alerts.stream()
                .filter(a -> a.getStatus().equalsIgnoreCase("RESOLVED"))
                .count();

        long cancelled = alerts.stream()
                .filter(a -> a.getStatus().equalsIgnoreCase("CANCELLED"))
                .count();

        System.out.println("Total Alerts: " + total);
        System.out.println("Active Alerts: " + active);
        System.out.println("Resolved Alerts: " + resolved);
        System.out.println("Cancelled Alerts: " + cancelled);

        System.out.println("\nSeverity-wise Alert Count:");

        Map<Severity, Long> result = alerts.stream()
                .collect(Collectors.groupingBy(
                        SOSAlert::getSeverity,
                        Collectors.counting()
                ));

        for (Severity severity : Severity.values()) {
            System.out.println(
                    severity + ": " +
                            result.getOrDefault(severity, 0L));
        }

        System.out.println("\nReport generated successfully.");
    }

    // 11. Export CSV Report

    private static void exportCSV() throws SQLException {

        System.out.println("\n--- EXPORTING ALERT REPORT ---");

        List<SOSAlert> alerts = alertDAO.getAllAlerts();

        String fileName = "EmergencySOS_Report.csv";

        try (FileWriter writer = new FileWriter(fileName)) {

            writer.write(
                    "Alert ID,Location,Description,Severity,Status,Alert Time\n"
            );

            for (SOSAlert alert : alerts) {

                writer.write(
                        alert.getAlertId() + ","
                                + csvValue(alert.getLocation()) + ","
                                + csvValue(alert.getDescription()) + ","
                                + alert.getSeverity() + ","
                                + alert.getStatus() + ","
                                + csvValue(alert.getAlertTime().toString())
                                + "\n"
                );
            }

            System.out.println(
                    "CSV report exported successfully: " + fileName);

        } catch (IOException e) {
            System.out.println("CSV Export Error: " + e.getMessage());
        }
    }

    private static String csvValue(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Input Validation

    private static void validateContact(
            String name, String phone, String relationship)
            throws InputValidationException {

        if (!name.matches("[\\p{L} .'-]+")) {
            throw new InputValidationException(
                    "Name contains invalid characters.");
        }

        if (!phone.matches("[0-9]{7,15}")) {
            throw new InputValidationException(
                    "Phone must contain 7 to 15 digits.");
        }

        if (relationship.length() > 50) {
            throw new InputValidationException(
                    "Relationship is too long.");
        }
    }

    private static String readRequired(String message)
            throws InputValidationException {

        System.out.print(message);

        String value = sc.nextLine().trim();

        if (value.isEmpty()) {
            throw new InputValidationException(
                    "This field cannot be empty.");
        }

        return value;
    }

    private static int readInt(String message) {

        while (true) {

            System.out.print(message);

            String value = sc.nextLine().trim();

            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}
