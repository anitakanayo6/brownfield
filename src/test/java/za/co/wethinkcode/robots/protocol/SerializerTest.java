package za.co.wethinkcode.robots.protocol;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class SerializerTest {

    @Test
    void testSerializeRequestContainsRobotName() {

        Request request = new Request(
                "bot1",
                "forward",
                new String[]{"5"}
        );

        String json = Serializer.toJsonReqString(request);

        assertTrue(json.contains("bot1"));
    }

    @Test
    void testSerializeRequestContainsCommand() {

        Request request = new Request(
                "bot1",
                "turn",
                new String[]{"left"}
        );

        String json = Serializer.toJsonReqString(request);

        assertTrue(json.contains("turn"));
    }

    @Test
    void testSerializeRequestContainsArguments() {

        Request request = new Request(
                "bot1",
                "forward",
                new String[]{"10"}
        );

        String json = Serializer.toJsonReqString(request);

        assertTrue(json.contains("10"));
    }

    @Test
    void testSerializeResponseContainsResult() {

        Response response = new Response(
                "OK",
                Map.of(),
                Map.of()
        );

        String json = Serializer.toJsonRespString(response);

        assertTrue(json.contains("OK"));
    }

    @Test
    void testSerializeResponseContainsMessage() {

        Response response = new Response(
                "OK",
                Map.of("message", "Done"),
                Map.of()
        );

        String json = Serializer.toJsonRespString(response);

        assertTrue(json.contains("Done"));
    }

    @Test
    void testSerializeResponseContainsState() {

        Response response = new Response(
                "OK",
                Map.of(),
                Map.of("direction", "NORTH")
        );

        String json = Serializer.toJsonRespString(response);

        assertTrue(json.contains("NORTH"));
    }
}