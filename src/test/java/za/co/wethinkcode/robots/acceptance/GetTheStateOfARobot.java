package za.co.wethinkcode.robots.acceptance;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GetTheStateOfARobot {

    private static final int DEFAULT_PORT = 5000;
    private static final String DEFAULT_IP = "localhost";

    private final RobotWorldClient serverClient = new RobotWorldClient();

    @BeforeEach
    void connectToServer() throws IOException {
        serverClient.connect(DEFAULT_IP, DEFAULT_PORT);
    }

    @AfterEach
    void disconnectFromServer() throws IOException {
        serverClient.disconnect();
    }

    @Test
    void robotExistsInWorldShouldReturnState() throws Exception {

        // Given that I am connected to a running Robot Worlds server
        assertTrue(serverClient.isConnected());

        // And a robot named "Sam" exists in the world
        String launchRequest = "{"
                + "\"robot\":\"Sam\","
                + "\"command\":\"launch\","
                + "\"arguments\":[\"shooter\",\"5\",\"5\"]"
                + "}";

        JsonNode launchResponse = serverClient.sendRequest(launchRequest);

        assertNotNull(launchResponse.get("result"));
        assertEquals("OK", launchResponse.get("result").asText());

        // When I request the state of robot "Sam"
        String stateRequest = "{"
                + "\"robot\":\"Sam\","
                + "\"command\":\"state\","
                + "\"arguments\":[]"
                + "}";

        JsonNode stateResponse = serverClient.sendRequest(stateRequest);
        System.out.println(stateResponse.toPrettyString());

        // Then I should receive an OK response
        assertNotNull(stateResponse.get("result"));
        assertEquals("OK", stateResponse.get("result").asText());

        // And the robot's state should be returned
        assertNotNull(stateResponse.get("state"));

        // And the response should contain the robot's name
//        assertEquals("Sam", stateResponse.get("robot").asText());

        // And the response should contain the robot's position
        assertNotNull(stateResponse.get("state").get("position"));

        // And the response should contain the robot's direction
        assertNotNull(stateResponse.get("state").get("direction"));
    }


    @Test
    @DisplayName("Given robot Sam does not exist, requesting state should return ERROR with a message")
    void robotDoesNotExitsInTheWorld() throws IOException {

        // Given that I am connected to the server
        assertTrue(serverClient.isConnected());

        // When I request the state of a robot that does not exist
        String stateRequest = "{"
                + "\"robot\":\"Sam\","
                + "\"command\":\"state\","
                + "\"arguments\":[]"
                + "}";

        JsonNode response = serverClient.sendRequest(stateRequest);

        // Then the response should indicate an error
        assertNotNull(response.get("result"));
        assertEquals("ERROR", response.get("result").asText());

        // And it should contain an explanatory message
        assertNotNull(response.get("data"));
        assertNotNull(response.get("data").get("message"));

        String message = response.get("data").get("message").asText();

        assertFalse(message.isEmpty());

        assertFalse(message.isBlank(), "Error message should not be empty");

        assertTrue(
                message.toLowerCase().contains("robot")
                        || message.toLowerCase().contains("not exist")
                        || message.toLowerCase().contains("not found")
                        || message.toLowerCase().contains("does not exist")
                        || message.toLowerCase().contains("unknown"),
                "Error message should indicate that the requested robot was not found, but was: " + message
        );

        // And no state object should be returned
        assertTrue(response.get("state") == null || response.get("state").isNull(),
                "Error response should not include a state object");
    }

}
