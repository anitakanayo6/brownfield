package za.co.wethinkcode.robots.acceptance;

import com.fasterxml.jackson.databind.JsonNode;

import org.junit.jupiter.api.*;

import java.io.IOException;


import static org.junit.jupiter.api.Assertions.*;

class LaunchRobotTests {
    private final static int DEFAULT_PORT = 5000;
    private final static String DEFAULT_IP = "localhost";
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
    void seeLaunchResult() throws Exception{
        String request = "{" +
                "  \"robot\": \"HAL\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response = serverClient.sendRequest(request);
        System.out.println(response.toPrettyString());

    }
    @Test
    void validLaunchShouldSucceed() throws Exception {
        // Given that I am connected to a running Robot Worlds server
        // And the world is of size 1x1 (The world is configured or hardcoded to this size)
        assertTrue(serverClient.isConnected());

        // When I send a valid launch request to the server
        String request = "{" +
                "  \"robot\": \"Lou\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response = serverClient.sendRequest(request);

        // Then I should get a valid response from the server

        assertNotNull(response.get("result"));
        assertEquals("OK", response.get("result").asText());

        // And the position 0,0
        assertNotNull(response.get("data"));
        assertNotNull(response.get("data").get("position"));
        assertEquals(0, response.get("data").get("position").asInt());
        assertEquals(0, response.get("data").get("position").asInt());

        // And I should also get the state of the robot
        assertNotNull(response.get("state"));
        System.out.println(response.toPrettyString());
    }
    @Test
    void invalidLaunchShouldFail() throws Exception{
        // Given that I am connected to a running Robot Worlds server
        assertTrue(serverClient.isConnected());

        // When I send a invalid launch request with the command "luanch" instead of "launch"
        String request = "{" +
                "\"robot\": \"HAL\"," +
                "\"command\": \"luanch\"," +
                "\"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode response = serverClient.sendRequest(request);

        // Then I should get an error response
        assertNotNull(response.get("result"));
        assertEquals("ERROR", response.get("result").asText());

        // And the message "Unsupported command"
        assertNotNull(response.get("data"));
        assertNotNull(response.get("data").get("message"));
        assertTrue(response.get("data").get("message").asText().contains("Unsupported command"));
    }
    @Test
    void WorldHasNoSpaceForaRobot() throws Exception {
//        Given that I am connected to the Robot Worlds server
//        And the world that I am in has not free space available

        assertTrue(serverClient.isConnected());
//        When I send a valid Launch request

//        String request = "{" +
//                "  \"robot\": \"HAL\"," +
//                "  \"command\": \"launch \"," +
//                "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
//                "}";

        String FirstRequest = "{" +
                "  \"robot\": \"Amina\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";

        JsonNode response = serverClient.sendRequest(FirstRequest);

        String SecondRequest = "{" +
                "  \"robot\": \"HEL\"," +
                "  \"command\": \"launch\"," +
                "  \"arguments\": [\"shooter\",\"5\",\"5\"]" +
                "}";
        JsonNode Secondresponse = serverClient.sendRequest(SecondRequest);
//        Then I should receive "ERROR" message/
        assertEquals("ERROR", Secondresponse.get("result").asText());



//        And the message should contain "No more space in the world."
//        assertTrue(
//                response.get("data")
//                        .get("message")
//                        .asText()
//                        .contains("No more space in the world")
//        );
    }

    @Test
    void launchDuplicateRobotNameShouldFail() throws Exception {
        // Given that I am connected to a running Robot Worlds server
        assertTrue(serverClient.isConnected());

        // And a robot named "Sam" already exists in the world
        String firstRequest = "{"
                + "\"robot\": \"Sam\","
                + "\"command\": \"launch\","
                + "\"arguments\": [\"shooter\",\"5\",\"5\"]"
                + "}";

        JsonNode firstResponse = serverClient.sendRequest(firstRequest);

        // Ensure the first launch succeeds
        assertEquals("OK", firstResponse.get("result").asText());

        // When I attempt to launch another robot with the same name
        String secondRequest = "{"
                + "\"robot\": \"Sam\","
                + "\"command\": \"launch\","
                + "\"arguments\": [\"shooter\",\"5\",\"5\"]"
                + "}";

        JsonNode secondResponse = serverClient.sendRequest(secondRequest);

        // Then I should receive an ERROR response
        assertNotNull(secondResponse.get("result"));
        assertEquals("ERROR", secondResponse.get("result").asText());

        // And the message should contain "Too many of you in this world."
        assertNotNull(secondResponse.get("data"));
        assertNotNull(secondResponse.get("data").get("message"));
        System.out.println(secondResponse.toPrettyString());
        assertTrue(secondResponse.get("data")
                .get("message")
                .asText()
                .contains("Too many"));

    }

}
