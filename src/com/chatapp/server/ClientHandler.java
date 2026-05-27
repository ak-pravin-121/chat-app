package com.chatapp.server;

import java.io.*;
import java.net.Socket;
import java.util.Map;

/**
 * ClientHandler - Runs in its own thread for each connected client.
 * Handles reading messages, commands, and disconnection.
 */
public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Map<String, ClientHandler> clients;
    private PrintWriter out;
    private BufferedReader in;
    private String nickname;

    // Simple Caesar cipher key for basic encryption
    private static final int CIPHER_KEY = 3;

    public ClientHandler(Socket socket, Map<String, ClientHandler> clients) {
        this.socket = socket;
        this.clients = clients;
    }

    @Override
    public void run() {
        try {
            in  = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            // Step 1: Get nickname
            out.println("WELCOME Enter your nickname:");
            String nick = in.readLine();

            if (nick == null || nick.trim().isEmpty()) {
                out.println("ERROR Invalid nickname. Disconnecting.");
                socket.close();
                return;
            }

            nick = nick.trim().replaceAll("\\s+", "_");

            if (clients.containsKey(nick)) {
                out.println("ERROR Nickname already taken. Disconnecting.");
                socket.close();
                return;
            }

            this.nickname = nick;
            clients.put(nickname, this);

            out.println("SUCCESS Welcome, " + nickname + "! Type /help for commands.");
            ChatServer.serverAnnouncement(nickname + " has joined the chat!");
            logConnection("connected");

            // Step 2: Read messages in a loop
            String rawMessage;
            while ((rawMessage = in.readLine()) != null) {
                String message = decrypt(rawMessage); // Decrypt incoming message

                if (message.startsWith("/")) {
                    handleCommand(message);
                } else {
                    ChatServer.broadcast(message, nickname);
                }
            }

        } catch (IOException e) {
            System.out.println("[" + ChatServer.timestamp() + "] Connection lost: " + nickname);
        } finally {
            disconnect();
        }
    }

    /** Handle chat commands */
    private void handleCommand(String command) {
        String[] parts = command.split(" ", 3);
        String cmd = parts[0].toLowerCase();

        switch (cmd) {
            case "/pm" -> {
                // Private message: /pm <nickname> <message>
                if (parts.length < 3) {
                    sendMessage("Usage: /pm <nickname> <message>");
                } else {
                    String target = parts[1];
                    String msg = parts[2];
                    if (target.equals(nickname)) {
                        sendMessage("You cannot PM yourself.");
                    } else {
                        boolean sent = ChatServer.privateMessage(msg, nickname, target);
                        if (!sent) sendMessage("User '" + target + "' not found.");
                    }
                }
            }
            case "/users" -> sendMessage(ChatServer.getOnlineUsers());
            case "/nick" -> {
                // Change nickname: /nick <new_name>
                if (parts.length < 2) {
                    sendMessage("Usage: /nick <new_nickname>");
                } else {
                    changeNickname(parts[1].trim());
                }
            }
            case "/quit" -> {
                sendMessage("Goodbye, " + nickname + "!");
                disconnect();
            }
            case "/help" -> sendMessage(
                    "Commands:\n" +
                    "  /pm <user> <msg>  - Private message\n" +
                    "  /users            - List online users\n" +
                    "  /nick <name>      - Change nickname\n" +
                    "  /quit             - Disconnect\n" +
                    "  /help             - Show this help"
            );
            default -> sendMessage("Unknown command: " + cmd + ". Type /help for commands.");
        }
    }

    /** Change this client's nickname */
    private void changeNickname(String newNick) {
        if (newNick.isEmpty()) { sendMessage("Nickname cannot be empty."); return; }
        if (clients.containsKey(newNick)) { sendMessage("Nickname already taken."); return; }

        clients.remove(nickname);
        String old = nickname;
        nickname = newNick;
        clients.put(nickname, this);
        ChatServer.serverAnnouncement(old + " changed nickname to " + nickname);
    }

    /** Send a message directly to this client */
    public void sendMessage(String message) {
        if (out != null) {
            out.println(encrypt(message)); // Encrypt outgoing
        }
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

    /** Clean up on disconnect */
    private void disconnect() {
        if (nickname != null) {
            clients.remove(nickname);
            ChatServer.serverAnnouncement(nickname + " has left the chat.");
            logConnection("disconnected");
        }
        try {
            if (!socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
    }

    /** Log connection events */
    private void logConnection(String action) {
        System.out.println("[" + ChatServer.timestamp() + "] [LOG] User '" + nickname
                + "' " + action + " from " + socket.getInetAddress().getHostAddress());
    }
}
