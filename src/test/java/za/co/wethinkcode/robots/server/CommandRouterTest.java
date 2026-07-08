package za.co.wethinkcode.robots.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.protocol.Request;
import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import static org.junit.jupiter.api.Assertions.*;

public class CommandRouterTest {

    private World world;
    private CommandRouter router;

    @BeforeEach
    void setUp() throws Exception {
        WorldConfig config = new WorldConfig("src/main/resources/config.properties");
        world = new World(config);
        router = new CommandRouter();
    }

    @Test
    void stateFailsIfRobotNotLaunched() {
        Request request = new Request(
                "hal",
                "state",
                new String[]{}
        );

        Response response = router.routeRequest(request, world);

        assertEquals("ERROR", response.getResult());
        assertTrue(response.getData().get("message").toString().contains("Launch first"));
    }

    @Test
    void testCommandRouterAllBranches() {
        // 1. Launch a robot successfully
        Request launchRequest = new Request(
                "hal",
                "launch",
                new String[]{"shooter", "5", "5"}
        );
        Response launchResponse = router.routeRequest(launchRequest, world);
        assertEquals("OK", launchResponse.getResult());

        // 2. State command
        Request stateRequest = new Request("hal", "state", new String[]{});
        Response stateResponse = router.routeRequest(stateRequest, world);
        assertEquals("OK", stateResponse.getResult());

        // 3. Look command
        Request lookRequest = new Request("hal", "look", new String[]{});
        Response lookResponse = router.routeRequest(lookRequest, world);
        assertEquals("OK", lookResponse.getResult());

        // 4. Forward command with valid arguments
        Request forwardRequest = new Request("hal", "forward", new String[]{"3"});
        Response forwardResponse = router.routeRequest(forwardRequest, world);
        assertEquals("OK", forwardResponse.getResult());

        // 5. Forward command with invalid arguments (NumberFormatException)
        Request forwardInvalidRequest = new Request("hal", "forward", new String[]{"abc"});
        Response forwardInvalidResponse = router.routeRequest(forwardInvalidRequest, world);
        assertEquals("ERROR", forwardInvalidResponse.getResult());
        assertEquals("Invalid number of steps", forwardInvalidResponse.getData().get("message"));

        // 6. Back command with valid arguments
        Request backRequest = new Request("hal", "back", new String[]{"2"});
        Response backResponse = router.routeRequest(backRequest, world);
        assertEquals("OK", backResponse.getResult());

        // 7. Back command with invalid arguments (NumberFormatException)
        Request backInvalidRequest = new Request("hal", "back", new String[]{"xyz"});
        Response backInvalidResponse = router.routeRequest(backInvalidRequest, world);
        assertEquals("ERROR", backInvalidResponse.getResult());
        assertEquals("Could not parse arguments", backInvalidResponse.getData().get("message"));

        // 8. Turn command with valid arguments
        Request turnRequest = new Request("hal", "turn", new String[]{"right"});
        Response turnResponse = router.routeRequest(turnRequest, world);
        assertEquals("OK", turnResponse.getResult());

        // 9. Fire command
        Request fireRequest = new Request("hal", "fire", new String[]{});
        Response fireResponse = router.routeRequest(fireRequest, world);
        assertEquals("OK", fireResponse.getResult());

        // 10. Reload command
        Request reloadRequest = new Request("hal", "reload", new String[]{});
        Response reloadResponse = router.routeRequest(reloadRequest, world);
        assertEquals("OK", reloadResponse.getResult());

        // 11. Repair command
        Request repairRequest = new Request("hal", "repair", new String[]{});
        Response repairResponse = router.routeRequest(repairRequest, world);
        assertEquals("OK", repairResponse.getResult());

        // 12. Exit / Quit command
        Request quitRequest = new Request("hal", "quit", new String[]{});
        Response quitResponse = router.routeRequest(quitRequest, world);
        assertEquals("OK", quitResponse.getResult());

        // 13. Exit command (different alias)
        // Launch again because we exited
        router.routeRequest(launchRequest, world);
        Request exitRequest = new Request("hal", "exit", new String[]{});
        Response exitResponse = router.routeRequest(exitRequest, world);
        assertEquals("OK", exitResponse.getResult());

        // 14. Unsupported command
        router.routeRequest(launchRequest, world);
        Request unsupportedRequest = new Request("hal", "jump", new String[]{});
        Response unsupportedResponse = router.routeRequest(unsupportedRequest, world);
        assertEquals("ERROR", unsupportedResponse.getResult());
        assertEquals("Unsupported command", unsupportedResponse.getData().get("message"));
    }

    @Test
    void testCommandRouterGeneralException() {
        // Trigger a NullPointerException inside the try-catch block by passing null request
        Response response = router.routeRequest(null, world);
        assertEquals("ERROR", response.getResult());
        assertTrue(response.getData().get("message").toString().startsWith("Server error:"));
    }
    @Test
    void unknownCommandReturnsError() {

        Request request = new Request(
                "hal",
                "unknown",
                new String[]{}
        );

        Response response = router.routeRequest(request, world);

        assertEquals("ERROR", response.getResult());
    }
    @Test
    void launchCommandReturnsOk() {

        Request request = new Request(
                "hal",
                "launch",
                new String[]{"sniper", "5", "5"}
        );

        Response response = router.routeRequest(request, world);

        assertEquals("OK", response.getResult());
    }
    @Test
    void forwardCommandReturnsResponse() {

        router.routeRequest(
                new Request(
                        "hal",
                        "launch",
                        new String[]{"sniper", "5", "5"}
                ),
                world
        );

        Request request = new Request(
                "hal",
                "forward",
                new String[]{"5"}
        );

        Response response = router.routeRequest(request, world);

        assertNotNull(response);
    }
    @Test
    void lookCommandReturnsResponse() {

        router.routeRequest(
                new Request(
                        "hal",
                        "launch",
                        new String[]{"sniper", "5", "5"}
                ),
                world
        );

        Request request = new Request(
                "hal",
                "look",
                new String[]{}
        );

        Response response = router.routeRequest(request, world);

        assertNotNull(response);
    }
    @Test
    void stateCommandReturnsOkAfterLaunch() {

        router.routeRequest(
                new Request(
                        "hal",
                        "launch",
                        new String[]{"sniper", "5", "5"}
                ),
                world
        );

        Request request = new Request(
                "hal",
                "state",
                new String[]{}
        );

        Response response = router.routeRequest(request, world);

        assertEquals("OK", response.getResult());
    }
    @Test
    void nullCommandReturnsError() {

        Request request = new Request(
                "hal",
                null,
                new String[]{}
        );

        Response response = router.routeRequest(request, world);

        assertEquals("ERROR", response.getResult());
    }
    @Test
    void emptyCommandReturnsError() {

        Request request = new Request(
                "hal",
                "",
                new String[]{}
        );

        Response response = router.routeRequest(request, world);

        assertEquals("ERROR", response.getResult());
    }
}
