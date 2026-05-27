package com.chatapp.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ChatServer - Multi-threaded Java Chat Server
 * Handles multiple clients via threads, supports group & private messaging.
 */
public class ChatServer {

    private static final int PORT = 12345;
    // Map of nickname -> ClientHandler
    private static final Map<String, ClientHandler> clients = new ConcurrentHashMap<>();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");

    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════╗");
        System.out.println("║    Java Chat Server v1.0       ║");
        System.out.println("╚════════════════════════════════╝");
        System.out.println("Server starting on port " + PORT + "...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("✅ Server is running. Waiting for clients...\n");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("[" + timestamp() + "] New connection from: "
                        + clientSocket.getInetAddress().getHostAddress());

                ClientHandler handler = new ClientHandler(clientSocket, clients);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    /** Broadcast a message to ALL connected clients */
    public static void broadcast(String message, String senderNick) {
        String formatted = "[" + timestamp() + "] [GROUP] " + senderNick + ": " + message;
        System.out.println(formatted);
        for (ClientHandler client : clients.values()) {
            client.sendMessage(formatted);
        }
    }

    /** Send a private message to a specific client */
    public static boolean privateMessage(String message, String senderNick, String targetNick) {
        ClientHandler target = clients.get(targetNick);
        if (target == null) return false;

        String formatted = "[" + timestamp() + "] [PRIVATE from " + senderNick + "]: " + message;
        target.sendMessage(formatted);

        // Also send copy to sender
        ClientHandler sender = clients.get(senderNick);
        if (sender != null) {
            sender.sendMessage("[" + timestamp() + "] [PRIVATE to " + targetNick + "]: " + message);
        }
        return true;
    }

    /** Notify all clients about a join/leave event */
    public static void serverAnnouncement(String message) {
        String formatted = "[" + timestamp() + "] *** SERVER: " + message + " ***";
        System.out.println(formatted);
        for (ClientHandler client : clients.values()) {
            client.sendMessage(formatted);
        }
    }

    /** Return list of online users */
    public static String getOnlineUsers() {
        if (clients.isEmpty()) return "No users online.";
        return "Online users: " + String.join(", ", clients.keySet());
    }

    public static String timestamp() {
        return LocalDateTime.now().format(FORMATTER);
    }
}
