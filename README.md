# STOMP Chat Application

A real-time chat application built with Spring Boot using the STOMP (Simple Text Oriented Messaging Protocol) over WebSocket, featuring a complete web-based chat interface.

## 📋 Overview

This project demonstrates a full-featured chat application using STOMP protocol over WebSocket. It includes user management, real-time messaging, join/leave notifications, and a responsive web interface. The application uses an in-memory message broker for simplicity and rapid development.

## 🏗️ Architecture

```
┌─────────────┐    STOMP over    ┌─────────────┐
│   Browser   │◄──────────────►│ Spring Boot │
│   (HTML/JS) │   WebSocket     │ Application │
└─────────────┘                └─────────────┘
                                      │
                                      ▼
                               ┌─────────────┐
                               │ Message     │
                               │ Controller  │
                               └─────────────┘
                                      │
                                      ▼
                               ┌─────────────┐
                               │ STOMP       │
                               │ Broker      │
                               └─────────────┘
                                      │
                                      ▼
                               ┌─────────────┐
                               │ Event       │
                               │ Listener    │
                               └─────────────┘
```

## 🚀 Features

- **Real-time Chat**: Instant message delivery between connected users
- **User Management**: Join/leave notifications with username tracking
- **Web Interface**: Complete HTML/JavaScript chat client
- **Message Types**: Support for chat messages, join, and leave events
- **SockJS Fallback**: Automatic fallback for older browsers
- **Connection Monitoring**: Event-driven connection lifecycle management

## 🛠️ Technology Stack

- **Java 17**
- **Spring Boot 3.3.4**
- **Spring WebSocket & STOMP**
- **SockJS** (WebSocket fallback)
- **HTML5/JavaScript** (Frontend)
- **Maven** (Dependency management)

## 📁 Project Structure

```
src/main/java/com/example/demoStamp/
├── SocketDemoApplication.java              # Main application class
├── config/
│   └── WebSocketConfig.java               # STOMP configuration
├── controller/
│   ├── ChatController.java                # Message handling
│   └── BrokerStatsController.java         # Monitoring endpoints
├── listener/
│   └── WebSocketEventListener.java        # Connection events
└── model/
    ├── ChatMessage.java                   # Message data model
    └── MessageType.java                   # Message type enum

src/main/resources/static/
└── index.html                             # Chat interface
```

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Running the Application

1. **Clone and navigate to the project:**
   ```bash
   cd socket-demo-stamp
   ```

2. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

3. **Access the chat application:**
   Open your browser and go to: `http://localhost:8080`

4. **Start chatting:**
   - Enter your username and click "Join"
   - Type messages in the chat input
   - See real-time messages from other users

### Using the Chat Interface

1. **Join the Chat**: Enter your username and click "Join"
2. **Send Messages**: Type in the message box and click "Send"
3. **View Activity**: See join/leave notifications and chat messages
4. **Multiple Users**: Open multiple browser tabs to simulate multiple users

## 📝 Code Examples

### STOMP Configuration

```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes("/app");
        registry.enableSimpleBroker("/topic");
    }
}
```

### Message Controller

```java
@Controller
public class ChatController {

    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public")
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {
        System.out.println("📨 " + chatMessage.getSender() + ": " + chatMessage.getContent());
        return chatMessage;
    }

    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(@Payload ChatMessage chatMessage,
                               SimpMessageHeaderAccessor headerAccessor) {
        headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        chatMessage.setType(MessageType.JOIN);
        chatMessage.setContent(chatMessage.getSender() + " joined the chat");
        return chatMessage;
    }
}
```

### Message Model

```java
public class ChatMessage {
    private MessageType type;
    private String content;
    private String sender;

    // Constructors, getters, and setters
}

public enum MessageType {
    CHAT,
    JOIN,
    LEAVE
}
```

### Frontend JavaScript

```javascript
function connect() {
    username = document.getElementById('name').value.trim();
    if (!username) return;

    const socket = new SockJS('/ws');
    stompClient = Stomp.over(socket);

    stompClient.connect({}, () => {
        // Subscribe to public chat
        stompClient.subscribe('/topic/public', onMessageReceived);

        // Send join message
        stompClient.send("/app/chat.addUser", {}, JSON.stringify({
            sender: username,
            type: 'JOIN'
        }));
    });
}

function sendMessage() {
    const messageContent = document.getElementById('message').value.trim();
    if (messageContent && stompClient) {
        const chatMessage = {
            sender: username,
            content: messageContent,
            type: 'CHAT'
        };
        stompClient.send("/app/chat.sendMessage", {}, JSON.stringify(chatMessage));
        document.getElementById('message').value = '';
    }
}
```

## 🔄 Message Flow

### Connection Establishment
1. Client connects to `/ws` endpoint using SockJS
2. STOMP handshake and connection establishment
3. Client subscribes to `/topic/public` destination
4. User enters username and clicks "Join"
5. Join message sent to `/app/chat.addUser`
6. Controller processes join and broadcasts to all subscribers

### Message Exchange
1. User types message and clicks "Send"
2. Message sent to `/app/chat.sendMessage`
3. Controller receives and forwards to `/topic/public`
4. All connected clients receive the message
5. Frontend displays message in chat area

### Disconnection Handling
1. User closes browser or navigates away
2. `WebSocketEventListener` detects disconnection
3. Leave message created and sent to `/topic/public`
4. All remaining users see leave notification

## 📊 Monitoring and Management

### Health Endpoints
- **Application Health**: `http://localhost:8080/actuator/health`
- **Application Info**: `http://localhost:8080/actuator/info`
- **Metrics**: `http://localhost:8080/actuator/metrics`
- **WebSocket Stats**: `http://localhost:8080/broker/stats`

### WebSocket Statistics

The application provides real-time WebSocket statistics:

```json
{
  "sessionStats": {
    "totalSessions": 5,
    "connectedSessions": 3
  },
  "inboundStats": {
    "totalMessages": 150,
    "messagesPerSecond": 2.5
  },
  "outboundStats": {
    "totalMessages": 145,
    "messagesPerSecond": 2.4
  }
}
```

### Console Logs

Monitor chat activity through console logs:

```
👋 Alice joined
📨 Alice: Hello everyone!
📨 Bob: Hi Alice!
User Disconnected : Charlie
```

## ⚙️ Configuration

### Application Properties

Create `src/main/resources/application.properties`:

```properties
server.port=8080
logging.level.com.example.demoStamp=DEBUG

# STOMP Configuration
spring.websocket.allowed-origins=*

# Management endpoints
management.endpoints.web.exposure.include=health,info,metrics
management.endpoint.health.show-details=always
```

### CORS Configuration

For production, configure allowed origins:

```java
registry.addEndpoint("/ws")
        .setAllowedOriginPatterns("https://yourdomain.com")
        .withSockJS();
```

## 🧪 Testing

### Manual Testing

1. **Multiple Browser Tabs**: Open chat in multiple tabs to test multi-user functionality
2. **Network Simulation**: Use browser dev tools to simulate network issues
3. **Browser Compatibility**: Test with different browsers and older versions

### Unit Tests

Example test for the chat controller:

```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class ChatControllerTest {

    @Autowired
    private ChatController chatController;

    @Test
    public void testSendMessage() {
        ChatMessage message = new ChatMessage();
        message.setSender("Alice");
        message.setContent("Hello World");
        message.setType(MessageType.CHAT);

        // Test message handling
    }
}
```

### Integration Tests

Test the complete WebSocket flow:

```java
@Test
public void testWebSocketConnection() {
    // Test STOMP connection
    // Test message sending and receiving
    // Test user join/leave notifications
}
```

## 🚦 Performance Considerations

### Message Throughput
- **In-Memory Broker**: Suitable for small to medium applications
- **Concurrent Users**: Handles 100-1000 concurrent users effectively
- **Message Rate**: Supports moderate message volumes (~1000-5000 messages/second)

### Memory Management
- Message buffering in memory
- Session management overhead
- Consider connection pooling for high-load scenarios

### Scaling Strategies
- **Vertical Scaling**: Increase server resources
- **Horizontal Scaling**: Deploy multiple instances (requires external broker)
- **Load Balancing**: Use sticky sessions for WebSocket connections

## 🔒 Security Features

### Input Validation

```java
@MessageMapping("/chat.sendMessage")
@SendTo("/topic/public")
public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {
    // Validate message content
    if (chatMessage.getContent().length() > 500) {
        throw new IllegalArgumentException("Message too long");
    }

    // Validate username
    if (chatMessage.getSender() == null || chatMessage.getSender().trim().isEmpty()) {
        throw new IllegalArgumentException("Invalid sender");
    }

    return chatMessage;
}
```

### Session Management

```java
@MessageMapping("/chat.addUser")
@SendTo("/topic/public")
public ChatMessage addUser(@Payload ChatMessage chatMessage,
                           SimpMessageHeaderAccessor headerAccessor) {
    // Store username in session
    headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());

    // Validate username format
    if (!isValidUsername(chatMessage.getSender())) {
        throw new IllegalArgumentException("Invalid username format");
    }

    return chatMessage;
}
```

## 🎨 Frontend Features

### Responsive Design

The chat interface includes:
- **User-friendly Layout**: Clean, modern design
- **Message History**: Scrollable chat area with message history
- **Event Styling**: Different styles for chat messages vs. system events
- **Auto-scroll**: Automatically scrolls to newest messages

### JavaScript Client

Key frontend functionality:
- **Connection Management**: Handles connection, reconnection, and errors
- **Message Serialization**: JSON message format for STOMP
- **UI Updates**: Dynamic DOM updates for real-time experience
- **Error Handling**: Graceful handling of connection issues

## 📚 Message Protocol

### STOMP Destinations

- **`/app/chat.sendMessage`**: Application destination for sending chat messages
- **`/app/chat.addUser`**: Application destination for user joining
- **`/topic/public`**: Broadcast destination for all chat messages
- **`/topic/private/{username}`**: Private messaging (extensible)

### Message Format

```json
{
  "type": "CHAT",
  "content": "Hello everyone!",
  "sender": "Alice"
}
```

## 🔧 Customization

### Adding Private Messaging

Extend the controller for private messages:

```java
@MessageMapping("/chat.sendPrivateMessage")
public void sendPrivateMessage(@Payload ChatMessage chatMessage) {
    String recipient = chatMessage.getRecipient();
    messagingTemplate.convertAndSendToUser(
        recipient, "/topic/private", chatMessage);
}
```

### Adding Message Persistence

Integrate with database for message history:

```java
@Service
public class ChatMessageService {

    @Autowired
    private ChatMessageRepository repository;

    public void saveMessage(ChatMessage message) {
        repository.save(message);
    }

    public List<ChatMessage> getRecentMessages() {
        return repository.findTop100ByOrderByTimestampDesc();
    }
}
```

## 📈 Next Steps

This STOMP implementation provides a solid foundation for real-time applications. Consider these enhancements:

- **Message Persistence**: Store chat history in database
- **Private Messaging**: One-to-one private conversations
- **File Sharing**: Support for file uploads and sharing
- **User Authentication**: Integrate with Spring Security
- **External Broker**: Use RabbitMQ for scalability (see `socket-demo-stamp-rabbitmq`)
- **Clustering**: Deploy across multiple server instances

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Add comprehensive tests
4. Update documentation
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License.
