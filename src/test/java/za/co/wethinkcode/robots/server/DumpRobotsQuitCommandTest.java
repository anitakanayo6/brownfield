package za.co.wethinkcode.robots.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.world.WorldConfig;
import za.co.wethinkcode.robots.protocol.Request;
import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.world.World;



import static org.junit.jupiter.api.Assertions.*;

public class DumpRobotsQuitCommandTest {
    private World world;
    private CommandRouter router;

    @BeforeEach
    void setUp() throws Exception {
        WorldConfig config = new WorldConfig(
                "src/main/resources/config.properties"
        );

        world = new World(config);
        router = new CommandRouter();
    }
    @Test
    void launch_returnsOK() {

        Request request = new Request(
                "hal",
                "launch",
                new String[]{"shooter", "5", "5"}
        );

        Response response = router.routeRequest(request, world);

        assertEquals("OK", response.getResult());
    }

    @Test
    void state_afterLaunch_returnsOK() {

        Request launch = new Request(
                "hal",
                "launch",
                new String[]{"shooter", "5", "5"}
        );

        router.routeRequest(launch, world);

        Request state = new Request(
                "hal",
                "state",
                new String[]{}
        );

        Response response = router.routeRequest(state, world);

        assertEquals("OK", response.getResult());
    }

    @Test
    void unknownCommand_returnsError() {

        Request request = new Request(
                "hal",
                "unknown",
                new String[]{}
        );

        Response response = router.routeRequest(request, world);

        assertEquals("ERROR", response.getResult());
    }

    @Test
    void robotMustLaunchBeforeState() {

        Request request = new Request(
                "hal",
                "state",
                new String[]{}
        );

        Response response = router.routeRequest(request, world);

        assertEquals("ERROR", response.getResult());
    }

    @Test
    void quit_returnsResponse() {

        Request launch = new Request(
                "hal",
                "launch",
                new String[]{"shooter", "5", "5"}
        );

        router.routeRequest(launch, world);

        Request quit = new Request(
                "hal",
                "quit",
                new String[]{}
        );

        Response response = router.routeRequest(quit, world);

        assertNotNull(response);
    }
}




