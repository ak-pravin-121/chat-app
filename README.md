# 💬 Java Chat Application — Project 5

## Overview
A real-time multi-client chat application using Java Socket Programming and Threads.
Supports group chat, private messaging, nickname management, and basic Caesar cipher encryption.

## Tech Stack
| Tool              | Purpose                      |
|-------------------|------------------------------|
| Java 17           | Programming language         |
| ServerSocket/Socket | Network communication      |
| Threads (Runnable)| Handle multiple clients      |
| Caesar Cipher     | Basic message encryption     |
| Console UI        | Simple text-based interface  |

## Architecture
```
[Client 1] ──┐
[Client 2] ──┤──► [ChatServer : port 12345] ──► broadcasts to all clients
[Client 3] ──┘
```

## How to Run

### Step 1 — Compile all files
```bash
cd chat-app
javac -d out src/com/chatapp/server/*.java src/com/chatapp/client/*.java
```

### Step 2 — Start the Server (Terminal 1)
```bash
java -cp out com.chatapp.server.ChatServer
```
You should see:
```
✅ Server is running. Waiting for clients...
```

### Step 3 — Start Client(s) (Terminal 2, 3, ...)
```bash
java -cp out com.chatapp.client.ChatClient
```
Enter your nickname when prompted. Open multiple terminals for multiple users.

## Chat Commands
| Command              | Description                      |
|----------------------|----------------------------------|
| (type normally)      | Send group message to everyone   |
| `/pm <user> <msg>`   | Send private message to one user |
| `/users`             | List all online users            |
| `/nick <new_name>`   | Change your nickname             |
| `/help`              | Show all commands                |
| `/quit`              | Disconnect from server           |

## Example Session
```
╔════════════════════════════════╗
║    Java Chat Client v1.0       ║
╚════════════════════════════════╝
Connecting to localhost:12345...
✅ Connected to server!

Enter your nickname: Alice
✅ Welcome, Alice! Type /help for commands.

You: Hello everyone!
[14:32:01] [GROUP] Alice: Hello everyone!

You: /pm Bob Hey Bob, meet me at 5!
[14:32:15] [PRIVATE to Bob]: Hey Bob, meet me at 5!

You: /users
Online users: Alice, Bob, Charlie
```

## Encryption
Messages use a Caesar cipher (shift = 3):
- Text is encrypted before sending to the server
- Decrypted on receipt at both server and other clients
- Commands (starting with `/`) are sent unencrypted

## Project Structure
```
chat-app/
└── src/com/chatapp/
    ├── server/
    │   ├── ChatServer.java      → Main server, manages connections
    │   └── ClientHandler.java   → Handles each client in a thread
    └── client/
        └── ChatClient.java      → Client with send/receive threads
```

## Features
- [x] Multi-client support via threads
- [x] Group messaging (broadcast)
- [x] Private messaging (/pm)
- [x] Nickname management
- [x] Connection logs on server
- [x] Basic Caesar cipher encryption
- [x] Graceful disconnect handling
- [x] Commands system (/help, /users, /nick, /quit)

## Deliverables Checklist
- [x] Server source code
- [x] Client source code
- [x] ClientHandler (threaded)
- [x] Demo instructions
- [x] README
