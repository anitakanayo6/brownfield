package za.co.wethinkcode.robots.server.commands;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.world.World;
import za.co.wethinkcode.robots.world.WorldConfig;

import static org.junit.jupiter.api.Assertions.*;

public class DumpCommandTest {

    @Test
    public void testExecuteReturnsOk() throws Exception {
        DumpCommand command = new DumpCommand();
        WorldConfig config = new WorldConfig("src/main/resources/config.properties");
        World world = new World(config);

        Response response = command.execute("dump", world);

        assertNotNull(response);
        assertEquals("OK", response.getResult());
        assertNull(response.getData());
        assertNull(response.getState());
    }
}