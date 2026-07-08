package za.co.wethinkcode.robots.protocol;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class ResponseTest {

    @Test
    void testGetResult() {

        Response response = new Response(
                "OK",
                Map.of(),
                Map.of()
        );

        assertEquals("OK", response.getResult());
    }

    @Test
    void testGetData() {

        Map<String, Object> data =
                Map.of("message", "Done");

        Response response = new Response(
                "OK",
                data,
                Map.of()
        );

        assertEquals("Done",
                response.getData().get("message"));
    }

    @Test
    void testGetState() {

        Map<String, Object> state =
                Map.of("direction", "NORTH");

        Response response = new Response(
                "OK",
                Map.of(),
                state
        );

        assertEquals("NORTH",
                response.getState().get("direction"));
    }

    @Test
    void testResponseWithNullState() {

        Response response = new Response(
                "ERROR",
                Map.of("message", "Failed"),
                null
        );

        assertNull(response.getState());
    }

    @Test
    void testToJsonContainsResult() {

        Response response = new Response(
                "OK",
                Map.of(),
                Map.of()
        );

        String json = response.toJson();

        assertTrue(json.contains("OK"));
    }

    @Test
    void testToJsonContainsMessage() {

        Response response = new Response(
                "OK",
                Map.of("message", "Success"),
                Map.of()
        );

        String json = response.toJson();

        assertTrue(json.contains("Success"));
    }
}