package com.mycompany.poe_part2;

import javax.swing.*;
import java.util.*;
import java.io.*;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

public class POE_PART2 {
    private static boolean exit = false;
    private static boolean loggedIn = false;
    private static int totalMessages = 0;
    private static int messageLimit = 0;
    private static int messageCount = 0;
    static List<JSONObject> sentMessages = new ArrayList<>();
    static final JSONArray messageStorage = new JSONArray();

    public static void main(String[] args) {
        JOptionPane.showMessageDialog(null, "Welcome to TalkPool.");

        // Step 1: User login
        loggedIn = login();

        if (!loggedIn) {
            JOptionPane.showMessageDialog(null, "Login failed. Exiting program.");
            System.exit(0);
        }

        // Step 2: Ask message limit
        setMessageLimit();

        // Step 3: Main menu loop with buttons
        while (!exit) {
            displayMenu();
        }
    }

    // ===== LOGIN FUNCTION =====
    static boolean login() {
        String username = JOptionPane.showInputDialog("Enter username:");
        String password = JOptionPane.showInputDialog("Enter password:");

        if ("mich_".equalsIgnoreCase(username) && "Michelle@1".equals(password)) {
            JOptionPane.showMessageDialog(null, "Login successful!");
            return true;
        } else {
            JOptionPane.showMessageDialog(null, "Login failed.");
            return false;
        }
    }

    // ===== SET MESSAGE LIMIT =====
    static void setMessageLimit() {
        try {
            messageLimit = Integer.parseInt(JOptionPane.showInputDialog("Enter how many messages you wish to send:"));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid number entered. Defaulting to 1 message.");
            messageLimit = 1;
        }
    }

    // ===== DISPLAY MENU WITH BUTTONS =====
    static void displayMenu() {
        String menu = """
                          Choose an option:
                          1) Send Messages
                          2) Show Recently Sent Messages
                          3) Display the sender and recipient of all sent messages
                          4) Display the longest sent message
                          5) Search Message ID
                          6) Search for all the messages sent to a particular recipient
                          7) Delete a message using Hash
                          8) Display full report of all messages
                          9) Quit                    
                          """;

        String choice = JOptionPane.showInputDialog(menu);
        if (choice == null) return;

        switch (choice) {
            case "1":
                sendMessage();
                break;
            case "2":
                showRecentlySentMessages();
                break;
            case "3":
                displaySenderAndRecipients();
                break;
            case "4":
                displayLongestMessage();
                break;
            case "5":
                searchMessageID();
                break;
            case "6":
                searchRecipient();
                break;
            case "7":
                deleteUsingHash();
                break;
            case "8":
                displayFullReport();
                break;
            case "9":
                exit = true;
                JOptionPane.showMessageDialog(null, "Exiting TalkPool. Goodbye!");
                saveMessagesToJSON();
                break;
            default:
                JOptionPane.showMessageDialog(null, "Invalid option.");
                break;
        }
    }

    // ===== SEND MESSAGE =====
    static void sendMessage() {
        long messageId = 10000000000L + new Random().nextInt(900000000);

        String recipient = JOptionPane.showInputDialog("Enter recipient number (+CCXXXXXXXXXX):");
        recipient = checkRecipient(recipient);
        if (recipient == null) return;

        String message = JOptionPane.showInputDialog("Enter your message (max 250 chars):");
        if (message == null || message.length() > 250) {
            JOptionPane.showMessageDialog(null, "Please enter a message of less than 250 characters.");
            return;
        }

        messageCount++; // Only counts real sent messages
        String[] words = message.trim().split("\\s+");
        String hash = String.format("%02d:%d:%s%s", Long.valueOf(Long.toString(messageId).substring(0, 2)),
                messageCount, words[0].toUpperCase(), words.length > 1 ? words[words.length - 1].toUpperCase() : "");

        String[] actions = {"Send", "Disregard", "Store"};
        int action = JOptionPane.showOptionDialog(null, "Choose what to do with this message:", "Message Options",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, actions, actions[0]);

        if (action == 1) {
            JOptionPane.showMessageDialog(null, "Message disregarded.");
            messageCount--; // Don't count disregarded messages
            return;
        }

        JSONObject jsonMessage = new JSONObject();
        jsonMessage.put("MessageID", messageId);
        jsonMessage.put("MessageHash", hash);
        jsonMessage.put ("Sender", "mich_");
        jsonMessage.put("Recipient", recipient);
        jsonMessage.put("Message", message);

        if (action == 2) {
            // Stored messages do not count as sent
            messageStorage.add(jsonMessage);
            messageCount--; // Revert count because it's stored, not sent
            JOptionPane.showMessageDialog(null, "Message stored.");
            return;
        }

        // Only sent messages increase totalMessages
        messageStorage.add(jsonMessage);
        sentMessages.add(jsonMessage);
        totalMessages++;

        JOptionPane.showMessageDialog(null,
                "Message Sent!\nMessage ID: " + messageId + "\nMessage Hash: " + hash + "\nRecipient: " + recipient
                        + "\nMessage: " + message + "\nMessages sent: " + totalMessages + "/" + messageLimit);
    }

    // ===== CHECK RECIPIENT METHOD =====
    private static String checkRecipient(String recipient) {
        if (recipient == null) return null;
        if (!recipient.matches("^\\+\\d{9,12}$")) {
            JOptionPane.showMessageDialog(null, "Invalid cellphone number format. Example: +27123456789");
            return null;
        }
        JOptionPane.showMessageDialog(null, "Cellphone number correctly captured");
        return recipient;
    }

    // ===== DISPLAY ALL SENT MESSAGES =====
    static void showRecentlySentMessages() {
        if (sentMessages.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No message has been sent.");
            return;
        }

        StringBuilder sb = new StringBuilder("Recently Sent Messages:\n");
        for (JSONObject msg : sentMessages) {
            sb.append("Message ID: ").append(msg.get("MessageID"))
                    .append("\nRecipient: ").append(msg.get("Recipient"))
                    .append("\n Message: ").append(msg.get("Message"))
                    .append("\n---------------");
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    // ===== DISPLAY SENDER AND RECIPIENTS =====
    static void displaySenderAndRecipients() {
        StringBuilder sb = new StringBuilder("Senders and Recipients:\n");
        for (JSONObject msg : sentMessages) {
            sb.append("Sender: ").append(msg.get("Sender"))
                    .append(", Recipient: ").append(msg.get("Recipient")).append("\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    // ===== DISPLAY LONGEST SENT MESSAGE =====
    static void displayLongestMessage() {
        JSONObject longest = null;
        for (JSONObject msg : sentMessages) {
            if (longest == null || msg.get("Message").toString().length() > longest.get("Message").toString().length()) {
                longest = msg;
            }
        }
        if (longest != null) {
            JOptionPane.showMessageDialog(null, "Longest Message:\nSender: " + longest.get("Sender")
                    + "\nRecipient: " + longest.get("Recipient") + "\nMessage: " + longest.get("Message"));
        } else {
            JOptionPane.showMessageDialog(null, "No message found.");
        }
    }

    // ===== SEARCH MESSAGE BY ID =====
    static void searchMessageID() {
        String input = JOptionPane.showInputDialog("Enter Message ID to search: ");
        for (JSONObject msg : sentMessages) {
            if (msg.get("MessageID").toString().equals(input)) {
                JOptionPane.showMessageDialog(null, "Found Message:\nRecipient: " + msg.get("Recipient")
                        + "\nMessage: " + msg.get("Message"));
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "Message ID not found.");
    }

    // ===== SEARCH MESSAGES BY RECIPIENT =====
    static void searchRecipient() {
        String input = JOptionPane.showInputDialog("Enter recipient number to search: ");
        StringBuilder sb = new StringBuilder("Messages for " + input + ":\n");
        boolean found = false;
        for (JSONObject msg : sentMessages) {
            if (msg.get("Recipient").toString().equals(input)) {
                found = true;
                sb.append("ID: ").append(msg.get("MessageID"))
                        .append("Message: ").append(msg.get("Message")).append("\n");
            }
        }
        JOptionPane.showMessageDialog(null, found ? sb.toString() : "No Messages found for recipient.");
    }

    // ===== DELETE MESSAGE USING HASH =====
    static void deleteUsingHash() {
        String input = JOptionPane.showInputDialog("Enter message hash to delete:");
        Iterator<JSONObject> iterator = sentMessages.iterator();
        while (iterator.hasNext()) {
            JSONObject msg = iterator.next();
            if (msg.get("MessageHash").equals(input)) {
                iterator.remove();
                totalMessages--;
                JOptionPane.showMessageDialog(null, "Message deleted.");
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "Message not found.");
    }

    // ===== DISPLAY FULL REPORT =====
    static void displayFullReport() {
        StringBuilder sb = new StringBuilder("Full Message Report:\n");
        for (JSONObject msg : sentMessages) {
            sb.append("ID: ").append(msg.get("MessageID"))
                    .append("\nHash: ").append(msg.get("MessageHash"))
                    .append("\nSender: ").append(msg.get("Sender"))
                    .append("\nRecipient: ").append(msg.get("Recipient"))
                    .append("\nMessage: ").append(msg.get("Message"))
                    .append("\n");
        }
        JOptionPane.showMessageDialog(null, sb.toString());
    }

    // ===== SAVE MESSAGES TO JSON =====
    static void saveMessagesToJSON() {
        try (FileWriter file = new FileWriter("storedMessages.json")) {
            file.write(messageStorage.toJSONString());
            file.flush();
            System.out.println("Stored messages saved to storedMessages.json");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
