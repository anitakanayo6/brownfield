package za.co.wethinkcode.robots.protocol;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RequestTest {

    @Test
    void testGetRobotName() {

        Request request = new Request(
                "bot1",
                "forward",
                new String[]{"5"}
        );

        assertEquals("bot1",
                request.getRobotName());
    }

    @Test
    void testGetCommand() {

        Request request = new Request(
                "bot1",
                "turn",
                new String[]{"left"}
        );

        assertEquals("turn",
                request.getCommand());
    }

    @Test
    void testGetArguments() {

        Request request = new Request(
                "bot1",
                "forward",
                new String[]{"10"}
        );

        assertEquals("10",
                request.getArguments()[0]);
    }

    @Test
    void testEmptyArguments() {

        Request request = new Request(
                "bot1",
                "look",
                new String[]{}
        );

        assertEquals(0,
                request.getArguments().length);
    }

    @Test
    void testMultipleArguments() {

        Request request = new Request(
                "bot1",
                "launch",
                new String[]{"sniper", "5", "5"}
        );

        assertEquals(3,
                request.getArguments().length);
    }

    @Test
    void testToJsonContainsCommand() {

        Request request = new Request(
                "bot1",
                "forward",
                new String[]{"5"}
        );

        String json = request.toJson();

        assertTrue(json.contains("forward"));
    }
}