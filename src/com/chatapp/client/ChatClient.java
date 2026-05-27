package com.chatapp.client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

/**
 * ChatClient - Console-based chat client.
 * Connects to ChatServer, sends and receives messages in real time.
 * Messages are encrypted using Caesar cipher before sending.
 */
public class ChatClient {

    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 12345;
    private static final int CIPHER_KEY = 3;

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private volatile boolean running = true;

    public static void main(String[] args) {
        new ChatClient().start();
    }

    public void start() {
        System.out.println("╔════════════════════════════════╗");
        System.out.println("║    Java Chat Client v1.0       ║");
        System.out.println("╚════════════════════════════════╝");
        System.out.println("Connecting to " + SERVER_HOST + ":" + SERVER_PORT + "...");

        try {
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            out    = new PrintWriter(socket.getOutputStream(), true);
            in     = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println("✅ Connected to server!\n");

            // Thread to receive messages from server
            Thread receiveThread = new Thread(this::receiveMessages);
            receiveThread.setDaemon(true);
            receiveThread.start();

            // Main thread handles sending
            sendMessages();

        } catch (IOException e) {
            System.err.println("❌ Could not connect to server: " + e.getMessage());
            System.err.println("Make sure the server is running on port " + SERVER_PORT);
        }
    }

    /** Read messages from server and print to console */
    private void receiveMessages() {
        try {
            String serverMsg;
            while (running && (serverMsg = in.readLine()) != null) {
                String decrypted = decrypt(serverMsg);

                // Handle server control messages
                if (decrypted.startsWith("WELCOME ")) {
                    System.out.println(decrypted.substring(8));
                } else if (decrypted.startsWith("SUCCESS ")) {
                    System.out.println("\n✅ " + decrypted.substring(8));
                    printPrompt();
                } else if (decrypted.startsWith("ERROR ")) {
                    System.out.println("\n❌ " + decrypted.substring(6));
                    running = false;
                } else {
                    System.out.println("\n" + decrypted);
                    printPrompt();
                }
            }
        } catch (IOException e) {
            if (running) System.out.println("\n❌ Disconnected from server.");
        }
        running = false;
    }

    /** Read user input and send to server */
    private void sendMessages() {
        Scanner scanner = new Scanner(System.in);
        while (running) {
            if (scanner.hasNextLine()) {
                String input = scanner.nextLine().trim();
                if (!input.isEmpty() && running) {
                    // Encrypt before sending (commands start with '/', don't encrypt them)
                    String toSend = input.startsWith("/") ? input : encrypt(input);
                    out.println(toSend);

                    // Local quit handling
                    if (input.equalsIgnoreCase("/quit")) {
                        running = false;
                        break;
                    }
                }
            }
        }
        System.out.println("Goodbye!");
        try { socket.close(); } catch (IOException ignored) {}
    }

    private void printPrompt() {
        System.out.print("You: ");
    }

    /** Encrypt message using Caesar cipher */
    private String encrypt(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                sb.append((char) ((c - base + CIPHER_KEY) % 26 + base));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Decrypt message using Caesar cipher */
    private String decrypt(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                sb.append((char) ((c - base - CIPHER_KEY + 26) % 26 + base));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
