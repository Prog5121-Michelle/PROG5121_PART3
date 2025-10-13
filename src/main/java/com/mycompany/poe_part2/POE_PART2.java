package com.mycompany.poe_part2;

import javax.swing.JOptionPane;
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
        try {
            messageLimit = Integer.parseInt(JOptionPane.showInputDialog("Enter how many messages you wish to send:"));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid number entered. Defaulting to 1 message.");
            messageLimit = 1;
        }

        // Step 3: Main menu loop
        while (!exit) {
            String menu = """
                          Choose an option:
                          1) Send Messages
                          2) Show Recently Sent Messages
                          3) Quit
                          """;

            String choice = JOptionPane.showInputDialog(menu);
            if (choice == null) continue;

            switch (choice) {
                case "1":
                    if (loggedIn) {
                        if (messageCount < messageLimit) {
                            sendMessage();
                        } else {
                            JOptionPane.showMessageDialog(null, "Message limit reached!");
                        }
                    }
                    break;

                case "2":
                    // Always show "Coming Soon"
                    JOptionPane.showMessageDialog(null, "Coming Soon.");
                    break;

                case "3":
                    exit = true;
                    JOptionPane.showMessageDialog(null, "Exiting TalkPool. Goodbye!");
                    saveMessagesToJSON();
                    break;

                default:
                    JOptionPane.showMessageDialog(null, "Invalid option. Please enter 1, 2, or 3.");
                    break;
            }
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
    // ===== SEND MESSAGE =====
    static void sendMessage() {
        long messageId = 10000000000L + new Random().nextInt(900000000);

        String recipient = JOptionPane.showInputDialog("Enter recipient number (+CCXXXXXXXXXX):");
        recipient = checkRecipient(recipient);
        if (recipient == null)
        return;       
        
        String message = JOptionPane.showInputDialog("Enter your message (max 250 chars):");
        if (message == null || message.length() > 250) {
            JOptionPane.showMessageDialog(null, "Please enter a message of less than 250 characters.");
            
            return;
        }

        messageCount++; // only counts real sent messages
        String[] words = message.trim().split("\\s+");
        String hash = String.format("%02d:%d:%s%s",
                Long.valueOf(Long.toString(messageId).substring(0, 2)),
                messageCount,
                words[0].toUpperCase(),
                words.length > 1 ? words[words.length - 1].toUpperCase() : "");

        String[] actions = {"Send", "Disregard", "Store"};
        int action = JOptionPane.showOptionDialog(null,
                "Choose what to do with this message:",
                "Message Options",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null, actions, actions[0]);

        if (action == 1) {
            JOptionPane.showMessageDialog(null, "Message disregarded.");
            messageCount--; // don't count disregarded messages
            return;
        }

        JSONObject jsonMessage = new JSONObject();
        jsonMessage.put("MessageID", messageId);
        jsonMessage.put("MessageHash", hash);
        jsonMessage.put("Recipient", recipient);
        jsonMessage.put("Message", message);

        if (action == 2) {
            // Stored messages do NOT count as sent
            messageStorage.add(jsonMessage);
            messageCount--; // revert count because it's stored, not sent
            JOptionPane.showMessageDialog(null, "Message stored.");
            return;
        }

        // Only sent messages increase totalMessages
        messageStorage.add(jsonMessage);
        totalMessages++;

        JOptionPane.showMessageDialog(null,
                "Message Sent!\n" +
                        "Message ID: " + messageId + "\n" +
                        "Message Hash: " + hash + "\n" +
                        "Recipient: " + recipient + "\n" +
                        "Message: " + message + "\n" +
                        "Messages sent: " + totalMessages + "/" + messageLimit);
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
     // PLACEHOLDER FEATURE
    static void showRecentlySentMessages() {
        JOptionPane.showMessageDialog(null, "Coming Soon.");
    }
}
