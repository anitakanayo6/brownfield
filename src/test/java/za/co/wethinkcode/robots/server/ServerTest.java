package za.co.wethinkcode.robots.server;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ServerTest {

    private final InputStream originalIn = System.in;
    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();

    @BeforeEach
    public void setUp() throws Exception {
        System.setOut(new PrintStream(capturedOut));
        clearClientHandlers();
    }

    @AfterEach
    public void tearDown() {
        System.setIn(originalIn);
        System.setOut(originalOut);
        clearClientHandlers();
    }

    @SuppressWarnings("unchecked")
    private void clearClientHandlers() {
        try {
            Field field = Server.class.getDeclaredField("clientHandlers");
            field.setAccessible(true);
            List<Object> handlers = (List<Object>) field.get(null);
            handlers.clear();
        } catch (Exception e) {
            // Field not found or inaccessible
        }
    }

    @Test
    public void testServerLifecycleAndStart() {
        // Feed 0 for port, 2 for max clients, then quit command for the CLI loop
        String input = "0\n2\nquit\n";
        System.setIn(new ByteArrayInputStream(input.getBytes()));

        Server server = new Server();

        // This will bind to port 0, start the accept thread, run the CLI, and stop cleanly
        server.start();

        String out = capturedOut.toString();
        assertTrue(out.contains("SERVER: listening on port 0") || out.contains("SERVER READY"));
        assertTrue(out.contains("Server stopped."));
        assertNotNull(server.getWorld());
    }

    @Test
    public void testServerClientConnectionAcceptance() throws Exception {
        // Start server in a background thread to allow asynchronous client connection
        String input = "0\n3\n"; // No quit command yet
        ByteArrayInputStream inStream = new ByteArrayInputStream(input.getBytes());
        System.setIn(inStream);

        Server server = new Server();

        Thread serverThread = new Thread(server::start);
        serverThread.start();

        // Give the server a small moment to initialize the ServerSocket
        ServerSocket socket = null;
        for (int i = 0; i < 50; i++) {
            try {
                Field socketField = Server.class.getDeclaredField("serverSocket");
                socketField.setAccessible(true);
                socket = (ServerSocket) socketField.get(server);
                if (socket != null && socket.isBound()) {
                    break;
                }
            } catch (Exception ignored) {}
            Thread.sleep(50);
        }

        assertNotNull(socket, "Server socket should be bound");
        int port = socket.getLocalPort();
        assertTrue(port > 0);

        // Connect a client socket
        try (Socket clientSocket = new Socket("localhost", port)) {
            // Read welcome message (which is in JSON response format)
            BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            String welcome = reader.readLine();
            assertTrue(welcome.contains("WELCOME TO ROBOT WORLD SERVER"), "Welcome message was: " + welcome);
        }

        // Stop the server
        server.stop();
        serverThread.join(1000);
    }

    @Test
    public void testServerClientRejectionWhenFull() throws Exception {
        // Start server with max client = 1
        String input = "0\n1\n";
        ByteArrayInputStream inStream = new ByteArrayInputStream(input.getBytes());
        System.setIn(inStream);

        Server server = new Server();

        Thread serverThread = new Thread(server::start);
        serverThread.start();

        // Retrieve server socket
        ServerSocket socket = null;
        for (int i = 0; i < 50; i++) {
            try {
                Field socketField = Server.class.getDeclaredField("serverSocket");
                socketField.setAccessible(true);
                socket = (ServerSocket) socketField.get(server);
                if (socket != null && socket.isBound()) {
                    break;
                }
            } catch (Exception ignored) {}
            Thread.sleep(50);
        }

        assertNotNull(socket);
        int port = socket.getLocalPort();

        // Connect first client (allowed)
        Socket clientSocket1 = new Socket("localhost", port);
        BufferedReader reader1 = new BufferedReader(new InputStreamReader(clientSocket1.getInputStream()));
        String welcome = reader1.readLine();
        assertTrue(welcome.contains("WELCOME TO ROBOT WORLD SERVER"), "Welcome message was: " + welcome);

        // Connect second client (rejected)
        try (Socket clientSocket2 = new Socket("localhost", port)) {
            BufferedReader reader2 = new BufferedReader(new InputStreamReader(clientSocket2.getInputStream()));
            String rejection = reader2.readLine();
            assertTrue(rejection.contains("Server is full. Try again later."), "Rejection message was: " + rejection);
        }

        clientSocket1.close();
        server.stop();
        serverThread.join(1000);
    }
}
