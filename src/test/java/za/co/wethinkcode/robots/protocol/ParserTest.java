package za.co.wethinkcode.robots.protocol;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ParserTest {

    @Test
    void testParseValidJson() {

        String json = """
                {
                    "robot":"bot1",
                    "command":"forward",
                    "arguments":["5"]
                }
                """;

        Request req = Parser.fromJson(json);

        assertEquals("bot1", req.getRobotName());
        assertEquals("forward", req.getCommand());
        assertEquals("5", req.getArguments()[0]);
    }
    @Test
    void testParseMissingCommand() {

        String json = """
    {
        "robot":"bot1"
    }
    """;

        assertThrows(IllegalArgumentException.class, () -> {
            Parser.fromJson(json);
        });
    }
    @Test

    void testParseMissingRobot() {

        String json = """
    {
        "command":"forward"
    }
    """;

        assertThrows(IllegalArgumentException.class, () -> {
            Parser.fromJson(json);
        });
    }
    @Test
    void testParseWithoutArguments() {

        String json = """
        {
            "robot":"bot1",
            "command":"look"
        }
        """;

        Request req = Parser.fromJson(json);

        assertEquals("look", req.getCommand());
        assertEquals(0, req.getArguments().length);
    }

}