/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package quickchat;

/**
 *
 * @author RC_Student_Lab
 */
import javax.swing.*;
import java.util.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class QuickChat{

    // ---------- PART 1: USER REGISTRATION ----------
    public static class Part1 {
        public String username;
        public String password;
        public String cellphone;

        public boolean checkUserName(String username) {
            return username != null && username.contains("_") && username.length() <= 5;
        }

        public boolean checkPasswordComplexity(String password) {
            if (password == null) return false;
            boolean hasUpper = false, hasDigit = false, hasSpecial = false;
            for (char c : password.toCharArray()) {
                if (Character.isUpperCase(c)) hasUpper = true;
                else if (Character.isDigit(c)) hasDigit = true;
                else if (!Character.isLetterOrDigit(c)) hasSpecial = true;
            }
            return hasUpper && hasDigit && hasSpecial && password.length() >= 8;
        }

        public String registerUser(String username, String password, String cellphone) {
            if (!checkUserName(username))
                return "Username is not correctly formatted. It must contain an underscore and be 5 characters or less.";
            if (!checkPasswordComplexity(password))
                return "Password is not correctly formatted. It must have a capital letter, a number, and a special character and be at least 8 characters long.";
            if (cellphone == null || !cellphone.matches("\\+27\\d{9}"))
                return "Cellphone is not correctly formatted. Use +27 followed by 9 digits.";

            this.username = username;
            this.password = password;
            this.cellphone = cellphone;
            return "User successfully registered!";
        }
    }

    // ---------- PART 2: MESSAGE CLASS ----------
    public static class Message {
        private String recipient;
        private String message;
        private String flag;
        private String id;
        private String hash;

        // Constructor for Part3 test data usage
        public Message(String recipient, String message, String flag) {
            this.recipient = recipient;
            this.message = message;
            this.flag = flag;
            this.id = generateID();
            this.hash = generateHash();
        }

        // Accessors
        public String getRecipient() { return recipient; }
        public String getMessage() { return message; }
        public String getFlag() { return flag; }
        public String getId() { return id; }
        public String getHash() { return hash; }

        // generate a simple ID
        private String generateID() {
            Random rand = new Random();
            int number = 1000 + rand.nextInt(9000);
            return "MSG" + number;
        }

        // generate a simple MD5 hash of the message (used as message hash)
        private String generateHash() {
            try {
                MessageDigest md = MessageDigest.getInstance("MD5");
                byte[] bytes = md.digest((recipient + message).getBytes());
                StringBuilder sb = new StringBuilder();
                for (byte b : bytes) sb.append(String.format("%02x", b & 0xff));
                return sb.toString();
            } catch (NoSuchAlgorithmException e) {
                return "HASH_ERROR";
            }
        }

        @Override
        public String toString() {
            return "Message ID: " + id +
                   "\nRecipient: " + recipient +
                   "\nMessage: " + message +
                   "\nFlag: " + flag +
                   "\nHash: " + hash + "\n";
        }
    }

    // ---------- PART 3: STORE DATA AND DISPLAY TASK REPORT ----------
    public static class Part3 {
        private List<Message> sentMessages = new ArrayList<>();
        private List<Message> disregardedMessages = new ArrayList<>();
        private List<Message> storedMessages = new ArrayList<>();
        private List<String> messageHashes = new ArrayList<>();
        private List<String> messageIDs = new ArrayList<>();

        public void populateTestData() {
            Message m1 = new Message("+27834557896", "Did you get the cake?", "Sent");
            Message m2 = new Message("+27838884567", "Where are you? You are late! I have asked you to be on time.", "Stored");
            Message m3 = new Message("+27834484567", "Yohoooo, I am at your gate.", "Disregard");
            Message m4 = new Message("0838884567", "It is dinner time!", "Sent");
            Message m5 = new Message("+27838884567", "Ok, I am leaving without you.", "Stored");

            addMessage(m1);
            addMessage(m2);
            addMessage(m3);
            addMessage(m4);
            addMessage(m5);
        }

        private void addMessage(Message m) {
            if (m == null) return;
            String flag = m.getFlag();
            if ("Sent".equalsIgnoreCase(flag)) sentMessages.add(m);
            else if ("Stored".equalsIgnoreCase(flag)) storedMessages.add(m);
            else if ("Disregard".equalsIgnoreCase(flag) || "Disregarded".equalsIgnoreCase(flag)) disregardedMessages.add(m);

            messageHashes.add(m.getHash());
            messageIDs.add(m.getId());
        }

        // 2a. Display the sender and recipient of all sent messages
        public void displaySendersAndRecipients() {
            if (sentMessages.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No sent messages to display.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            for (Message m : sentMessages) {
                sb.append("Sender: Developer\nRecipient: ").append(m.getRecipient()).append("\n\n");
            }
            JOptionPane.showMessageDialog(null, sb.toString(), "Senders & Recipients", JOptionPane.INFORMATION_MESSAGE);
        }

        // 2b. Display the longest sent message
        public void displayLongestSentMessage() {
            if (sentMessages.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No sent messages.");
                return;
            }
            Message longest = sentMessages.get(0);
            for (Message m : sentMessages) {
                if (m.getMessage() != null && m.getMessage().length() > longest.getMessage().length()) {
                    longest = m;
                }
            }
            JOptionPane.showMessageDialog(null, "Longest Sent Message:\n\n" + longest.getMessage(), "Longest Message", JOptionPane.INFORMATION_MESSAGE);
        }

        // 2c. Search for a message ID and display the corresponding recipient and message
        public void searchByMessageID(String id) {
            if (id == null || id.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "No ID entered.");
                return;
            }
            for (Message m : sentMessages) {
                if (id.equals(m.getId())) {
                    JOptionPane.showMessageDialog(null,
                            "Message Found:\nRecipient: " + m.getRecipient() + "\nMessage: " + m.getMessage(),
                            "Search Result", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
            }
            // also search in stored messages per instruction (if desired)
            for (Message m : storedMessages) {
                if (id.equals(m.getId())) {
                    JOptionPane.showMessageDialog(null,
                            "Message Found (stored):\nRecipient: " + m.getRecipient() + "\nMessage: " + m.getMessage(),
                            "Search Result", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
            }
            JOptionPane.showMessageDialog(null, "Message ID not found.", "Search Result", JOptionPane.WARNING_MESSAGE);
        }

        // 2d. Search for all messages sent to a particular recipient (searches sent + stored)
        public void searchMessagesByRecipient(String recipient) {
            if (recipient == null || recipient.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "No recipient entered.");
                return;
            }
            StringBuilder sb = new StringBuilder();
            for (Message m : sentMessages) {
                if (recipient.equals(m.getRecipient())) sb.append(m.getMessage()).append("\n\n");
            }
            for (Message m : storedMessages) {
                if (recipient.equals(m.getRecipient())) sb.append(m.getMessage()).append("\n\n");
            }
            if (sb.length() == 0) JOptionPane.showMessageDialog(null, "No messages found for " + recipient);
            else JOptionPane.showMessageDialog(null, "Messages for " + recipient + ":\n\n" + sb.toString());
        }

        // 2e. Delete a message using the message hash (searches stored messages)
        public void deleteMessageByHash(String hash) {
            if (hash == null || hash.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "No hash entered.");
                return;
            }
            Iterator<Message> it = storedMessages.iterator();
            while (it.hasNext()) {
                Message m = it.next();
                if (hash.equals(m.getHash())) {
                    it.remove();
                    messageHashes.remove(hash);
                    messageIDs.remove(m.getId());
                    JOptionPane.showMessageDialog(null, "Message \"" + m.getMessage() + "\" successfully deleted.");
                    return;
                }
            }
            JOptionPane.showMessageDialog(null, "Message hash not found.");
        }

        // 2f. Display a report that lists the full details of all the sent messages
        public void displayReport() {
            StringBuilder sb = new StringBuilder("===== SENT MESSAGES REPORT =====\n\n");
            if (sentMessages.isEmpty()) sb.append("No sent messages.\n");
            else {
                for (Message m : sentMessages) {
                    sb.append(m.toString()).append("\n");
                }
            }
            JOptionPane.showMessageDialog(null, sb.toString(), "Sent Messages Report", JOptionPane.INFORMATION_MESSAGE);
        }

        // Helper to get a sample message ID from sent messages (useful for testing)
        public String getAnySentMessageID() {
            if (sentMessages.isEmpty()) return "";
            return sentMessages.get(0).getId();
        }

        // Helper to get the hash of message 2 (used in unit test description)
        public String getStoredMessageHashForIndex(int index) {
            if (index < 0 || index >= storedMessages.size()) return "";
            return storedMessages.get(index).getHash();
        }
    }

    // ---------- TOP-LEVEL MAIN: Choose which part to run (we will run Part3 demo) ----------
    public static void main(String[] args) {
        Part3 part3 = new Part3();
        part3.populateTestData();

        String[] options = {
            "Display Sender & Recipient (Sent)",
            "Display Longest Sent Message",
            "Search Message by ID",
            "Search Messages by Recipient",
            "Delete Message by Hash",
            "Display Report (Sent messages)",
            "Exit"
        };

        boolean running = true;
        while (running) {
            int choice = JOptionPane.showOptionDialog(null,
                    "Choose an option:",
                    "Part 3 - QuickChat Reporting",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    options,
                    options[0]);

            if (choice == JOptionPane.CLOSED_OPTION || choice == 6) {
                running = false;
                break;
            }

            switch (choice) {
                case 0:
                    part3.displaySendersAndRecipients();
                    break;
                case 1:
                    part3.displayLongestSentMessage();
                    break;
                case 2: {
                    String id = JOptionPane.showInputDialog("Enter Message ID to search:");
                    if (id != null) part3.searchByMessageID(id.trim());
                    break;
                }
                case 3: {
                    String rec = JOptionPane.showInputDialog("Enter Recipient Number (+27... or local):");
                    if (rec != null) part3.searchMessagesByRecipient(rec.trim());
                    break;
                }
                case 4: {
                    String hash = JOptionPane.showInputDialog("Enter Message Hash to delete:");
                    if (hash != null) part3.deleteMessageByHash(hash.trim());
                    break;
                }
                case 5:
                    part3.displayReport();
                    break;
                default:
                    JOptionPane.showMessageDialog(null, "Invalid choice.");
            }
        }

        // End message
        JOptionPane.showMessageDialog(null, "Part 3 session ended.");
        System.exit(0);
    }
}
