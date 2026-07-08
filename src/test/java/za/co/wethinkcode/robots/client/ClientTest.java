package za.co.wethinkcode.robots.client;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class ClientTest {

    @Test
    void parseInput_singleWord() {
        String[] result = Client.parseInput("look");

        assertEquals(1, result.length);
        assertEquals("look", result[0]);
    }

    @Test
    void parseInput_multipleWords() {
        String[] result = Client.parseInput("forward 10");

        assertEquals(2, result.length);
        assertEquals("forward", result[0]);
        assertEquals("10", result[1]);
    }

    @Test
    void parseInput_turnCommand() {
        String[] result = Client.parseInput("turn left");

        assertEquals(2, result.length);
        assertEquals("turn", result[0]);
        assertEquals("left", result[1]);
    }

    @Test
    void parseInput_trimsWhitespace() {
        String[] result = Client.parseInput("   fire   ");

        assertEquals(1, result.length);
        assertEquals("fire", result[0]);
    }

    @Test
    void parseInput_handlesExtraSpaces() {
        String[] result = Client.parseInput("forward     5");

        assertEquals(2, result.length);
        assertEquals("forward", result[0]);
        assertEquals("5", result[1]);
    }

    @Test
    void parseInput_launchCommand() {
        String[] result = Client.parseInput("launch HAL");

        assertEquals(2, result.length);
        assertEquals("launch", result[0]);
        assertEquals("HAL", result[1]);
    }

    @Test
    void printInstructions_displaysCommands() {

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        System.setOut(new PrintStream(output));

        Client.printInstructions();

        System.setOut(originalOut);

        String printed = output.toString();

        assertTrue(printed.contains("TOY ROBOT CLIENT"));
        assertTrue(printed.contains("launch"));
        assertTrue(printed.contains("forward"));
        assertTrue(printed.contains("look"));
        assertTrue(printed.contains("repair"));
    }

    @Test
    void displayResponse_successResponse() {

        String response =
                "{\"result\":\"OK\",\"data\":{\"message\":\"Done\"}}";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        System.setOut(new PrintStream(output));

        Client.displayResponse(response);

        System.setOut(originalOut);

        String printed = output.toString();

        assertTrue(printed.contains("SUCCESS"));
    }

    @Test
    void displayResponse_errorResponse() {

        String response =
                "{\"result\":\"ERROR\",\"data\":{\"message\":\"Failed\"}}";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        System.setOut(new PrintStream(output));

        Client.displayResponse(response);

        System.setOut(originalOut);

        String printed = output.toString();

        assertTrue(printed.contains("ERROR"));
    }

    @Test
    void displayResponse_containsMessage() {

        String response =
                "{\"result\":\"OK\",\"message\":\"Reloaded\"}";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        System.setOut(new PrintStream(output));

        Client.displayResponse(response);

        System.setOut(originalOut);

        String printed = output.toString();

        assertTrue(printed.contains("Reloaded"));
    }

    @Test
    void displayResponse_containsTelemetry() {

        String response =
                "{\"result\":\"OK\",\"state\":{\"position\":[0,1],\"direction\":\"NORTH\",\"shields\":5,\"shots\":5}}";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        System.setOut(new PrintStream(output));

        Client.displayResponse(response);

        System.setOut(originalOut);

        String printed = output.toString();

        assertTrue(printed.contains("Position"));
        assertTrue(printed.contains("Direction"));
        assertTrue(printed.contains("Shields"));
        assertTrue(printed.contains("Shots"));
    }

    @Test
    void displayResponse_radarObjects() {

        String response =
                "{\"result\":\"OK\",\"objects\":[{\"direction\":\"NORTH\",\"type\":\"ROBOT\",\"distance\":3}]}";

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        System.setOut(new PrintStream(output));

        Client.displayResponse(response);

        System.setOut(originalOut);

        String printed = output.toString();

        assertTrue(printed.contains("TARGET FOUND"));
        assertTrue(printed.contains("NORTH"));
    }
}