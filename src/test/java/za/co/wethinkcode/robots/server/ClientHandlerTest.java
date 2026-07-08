package za.co.wethinkcode.robots.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.world.WorldConfig;
import za.co.wethinkcode.robots.world.World;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.jupiter.api.Assertions.*;

public class ClientHandlerTest {

    private World world;

    @BeforeEach
    void setUp() throws Exception {
        WorldConfig config = new WorldConfig(
                "src/main/resources/config.properties"
        );

        world = new World(config);

    }

    private int startServer(World w) throws Exception {
        ServerSocket ss = new ServerSocket(0);
        int port = ss.getLocalPort();

        Thread t = new Thread(() -> {
            try {
                Socket client = ss.accept();
                new ClientHandler(client, w).run();
                ss.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        t.setDaemon(true);
        t.start();

        Thread.sleep(200);
        return port;
    }

    private String send(int port, String json) throws Exception {
        try (Socket s = new Socket("localhost", port)) {
            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

            out.println(json);
            return in.readLine();
        }
    }

    @Test
    void launch_returnsResponse() throws Exception {
        int port = startServer(world);

        String r = send(port,
                "{\"robot\":\"hal\",\"command\":\"launch\",\"arguments\":[\"shooter\",5,5]}");

        assertNotNull(r);
        assertTrue(r.contains("result") || r.contains("{"));
    }

    @Test
    void launch_returnsJson() throws Exception {
        int port = startServer(world);

        String r = send(port,
                "{\"robot\":\"hal\",\"command\":\"launch\",\"arguments\":[\"shooter\",5,5]}");

        assertTrue(r.trim().startsWith("{"));
    }

    @Test
    void look_afterLaunch_returnsResponse() throws Exception {
        int port = startServer(world);

        try (Socket s = new Socket("localhost", port)) {
            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

            out.println("{\"robot\":\"hal\",\"command\":\"launch\",\"arguments\":[\"shooter\",5,5]}");
            assertNotNull(in.readLine());

            out.println("{\"robot\":\"hal\",\"command\":\"look\",\"arguments\":[]}");
            String r = in.readLine();

            assertNotNull(r);
            assertTrue(r.contains("{"));
        }
    }

    @Test
    void state_afterLaunch_returnsResponse() throws Exception {
        int port = startServer(world);

        try (Socket s = new Socket("localhost", port)) {
            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

            out.println("{\"robot\":\"hal\",\"command\":\"launch\",\"arguments\":[\"shooter\",5,5]}");
            assertNotNull(in.readLine());

            out.println("{\"robot\":\"hal\",\"command\":\"state\",\"arguments\":[]}");
            String r = in.readLine();

            assertNotNull(r);
            assertTrue(r.contains("{"));
        }
    }

    @Test
    void unknownCommand_returnsError() throws Exception {
        int port = startServer(world);

        try (Socket s = new Socket("localhost", port)) {
            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

            out.println("{\"robot\":\"hal\",\"command\":\"launch\",\"arguments\":[\"shooter\",5,5]}");
            assertNotNull(in.readLine());

            out.println("{\"robot\":\"hal\",\"command\":\"unknown\",\"arguments\":[]}");
            String r = in.readLine();

            assertNotNull(r);
            assertTrue(r.toLowerCase().contains("error") || r.contains("ERROR"));
        }
    }

    @Test
    void exit_closesConnection() throws Exception {
        int port = startServer(world);

        try (Socket s = new Socket("localhost", port)) {
            PrintWriter out = new PrintWriter(s.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));

            out.println("{\"robot\":\"hal\",\"command\":\"launch\",\"arguments\":[\"shooter\",5,5]}");
            assertNotNull(in.readLine());

            out.println("{\"robot\":\"hal\",\"command\":\"exit\",\"arguments\":[]}");

            String r = in.readLine();
            assertTrue(r == null || r.contains("{"));
        }
    }
}


