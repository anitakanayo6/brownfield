package za.co.wethinkcode.robots.acceptance;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import za.co.wethinkcode.robots.server.RobotWorldClient;
import za.co.wethinkcode.robots.server.robot.RobotWorldJsonClient;


public class LookTests {

    private static final String HOST = "localhost";
    private static final int PORT = 5000;

    private final RobotWorldClient client = new RobotWorldJsonClient();

    @BeforeEach
    void connectToServer() throws Exception {
        client.connect(HOST, PORT);
    }

    @AfterEach
    void disconnectFromServer() throws Exception {
        client.disconnect();
    }

    @Test
    void lookInEmptyWorldReturnsVisibleEdges() throws Exception {
        assertTrue(client.isConnected());

        String robotName = "HAL";

        // Given that I am connected to a running Robot Worlds server
        // And I have launched a robot in an empty 1x1 world
        String launchRequest = String.format(
                "{\"robot\":\"%s\",\"command\":\"launch\",\"arguments\":[\"shooter\",\"5\",\"5\"]}",
                robotName
        );

        JsonNode launchResponse = client.sendRequest(launchRequest);

//        System.out.println("LAUNCH RESPONSE:");
//        System.out.println(launchResponse.toPrettyString());


        assertEquals(
                "OK",
                launchResponse.get("result").asText()

                //launchResponse.toPrettyString()
        );

        // Given that I have launched a robot in an empty 1x1 world
        // When I send a valid look request
        String lookRequest = String.format(
                "{\"robot\":\"%s\",\"command\":\"look\",\"arguments\":[]}",
                robotName
        );

        JsonNode lookResponse = client.sendRequest(lookRequest);
        System.out.println(launchResponse.toPrettyString());

//        System.out.println("LOOK RESPONSE:");
//        System.out.println(lookResponse.toPrettyString());

        // Then I should get an OK response
        assertEquals(
                "OK",
                lookResponse.get("result").asText()
                //lookResponse.toPrettyString()
        );
        // And the response should include an objects list
        JsonNode data = lookResponse.get("data");
        assertNotNull(data);
        assertTrue(data.has("objects"));

        JsonNode objects = data.get("objects");
        assertTrue(objects.isArray());

        // And the empty 1x1 world should show four visible edges
        assertEquals(4, objects.size());

        Set<String> directions = new HashSet<>();

        for (JsonNode object : objects) {
            assertEquals("EDGE", object.get("type").asText());
            assertEquals(1, object.get("distance").asInt());
            directions.add(object.get("direction").asText());
        }

        assertEquals(Set.of("EAST", "WEST", "SOUTH", "NORTH"), directions);

        // And the response should include the robot state
        JsonNode state = lookResponse.get("state");
        assertNotNull(state);
        assertTrue(state.has("position"));
        assertTrue(state.has("direction"));

        assertTrue(state.has("shields"));
        assertTrue(state.has("shots"));
        assertTrue(state.has("status"));

    }



}