# ClientServerMsgExample - Real-Time Chat App

A JavaFX chat application demonstrating real-time bidirectional messaging between two users over **localhost** using Java Sockets.

## Features

- 🟢 **Real-time messaging** - messages appear instantly on both sides
- 💬 **Chat bubbles** - sent messages (green) vs received (white) with sender labels
- 🔄 **Persistent connection** - no need to reconnect between messages
- ⌨️ **Enter key support** - send messages with Enter or the Send button
- 📡 **System status messages** - connection state shown inline in chat
- 🔒 **Localhost only** - all traffic stays on `127.0.0.1:6666`

## How to Run

> **Requires:** Java 21+, Maven, JavaFX 20+


### Steps to chat:

1. Launch the app
2. Expand the **"Chat"** section in the accordion
3. Click **"User 2 (Server)"** - this opens the server window and starts listening
4. Click **"User 1 (Client)"** - this connects to the server automatically
5. Type and send messages from either window - they appear in real time on both sides!

## Architecture

```
MainController  opens──►  ServerView (port 6666, ServerSocket)
                            │
                            │  TCP Socket (localhost:6666)
                            │
                opens──►  ClientView (connects to localhost:6666)
```

### Key classes

| Class | Role |
|---|---|
| `NetworkApplication` | JavaFX entry point |
| `MainController` | Main window — port tester + launches chat windows |
| `ServerView` | User 2: binds `ServerSocket` on port 6666, accepts one client, reads/writes in a background thread |
| `ClientView` | User 1: connects `Socket` to `localhost:6666`, reads/writes in a background thread |

### Protocol

Both sides use `DataInputStream.readUTF()` / `DataOutputStream.writeUTF()` over a **persistent TCP connection**. A background thread continuously reads incoming messages and dispatches UI updates via `Platform.runLater()`.

## What Was Completed

The original skeleton had:
- Empty `ServerView` and `ClientView` classes
- FXML UI layouts with no backing logic
- Chat buttons in the main form with no `onAction` handlers

**Implemented:**
- Full `ServerView` controller - `ServerSocket`, background listener thread, send/receive
- Full `ClientView` controller - `Socket`, retry-on-connect logic, background listener thread
- Chat bubble UI (HBox + TextFlow) with color-coded sender labels
- System status messages (connecting, connected, disconnected)
- `openUserOne()` / `openUserTwo()` methods in `MainController` wired to FXML
- Fixed `server-view.fxml` namespace issue
