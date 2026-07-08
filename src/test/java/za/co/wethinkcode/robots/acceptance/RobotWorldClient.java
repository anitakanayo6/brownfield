package za.co.wethinkcode.robots.acceptance;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.*;
import java.net.Socket;


public class RobotWorldClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public void connect(String ip, int port) throws IOException {

        socket = new Socket(ip, port);
        in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
        );
        out = new PrintWriter(
                 socket.getOutputStream(), true
        );
//        // The team server sends a welcome message immediately after connection.
//        // Read and discard it so the first test request receives its own response.
//        in.readLine();

    }

    public JsonNode sendRequest(String request) throws IOException {

        out.println(request);

        String reply = in.readLine();
        return new ObjectMapper().readTree(reply);

    }

    public void disconnect() throws IOException {

        socket.close();

    }

    public boolean isConnected() {

        return socket != null && socket.isConnected();

    }



}
