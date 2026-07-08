package za.co.wethinkcode.robots.world;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

class WorldConfigTest {

    @TempDir
    Path tempDir;

    private Path configFile;

    // Writes a default properties file before each test
    @BeforeEach
    void setUp() throws IOException {
        configFile = tempDir.resolve("world.properties");
        writeProperties(configFile, buildDefaultProps());
    }

    // Helpers

    private Properties buildDefaultProps() {
        Properties props = new Properties();
        props.setProperty("world.width", "200");
        props.setProperty("world.height", "200");
        props.setProperty("visibility", "50");
        props.setProperty("shield.repair.time", "10");
        props.setProperty("reload.time", "5");
        props.setProperty("max.shield.strength", "3");
        return props;
    }

    private void writeProperties(Path path, Properties props) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(path.toFile())) {
            props.store(fos, null);
        }
    }

    // Constructor: basic world loading

    @Test
    void constructor_loadsWidthCorrectly() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        assertEquals(200, config.getWidth());
    }

    @Test
    void constructor_loadsHeightCorrectly() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        assertEquals(200, config.getHeight());
    }

    @Test
    void constructor_loadsVisibilityCorrectly() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        assertEquals(50, config.getVisibility());
    }

    @Test
    void constructor_loadsShieldRepairTimeCorrectly() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        assertEquals(10, config.getShieldRepairTime());
    }

    @Test
    void constructor_loadsReloadTimeCorrectly() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        assertEquals(5, config.getReloadTime());
    }

    @Test
    void constructor_loadsMaxShieldStrengthCorrectly() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        assertEquals(3, config.getMaxShieldStrength());
    }

    @Test
    void constructor_invalidFilePath_throwsException() {
        assertThrows(Exception.class, () -> new WorldConfig("nonexistent/path/world.properties"));
    }

    // loadObstacles

    @Test
    void loadObstacles_noObstaclesInFile_returnsEmptyList() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        assertTrue(config.getObstacles().isEmpty());
    }

    @Test
    void loadObstacles_singleObstacle_returnsOneObstacle() throws Exception {
        Properties props = buildDefaultProps();
        props.setProperty("obstacle.1", "10,20,30,40");
        writeProperties(configFile, props);

        WorldConfig config = new WorldConfig(configFile.toString());
        assertEquals(1, config.getObstacles().size());
    }

    @Test
    void loadObstacles_multipleObstacles_returnsAllObstacles() throws Exception {
        Properties props = buildDefaultProps();
        props.setProperty("obstacle.1", "10,20,30,40");
        props.setProperty("obstacle.2", "-50,-50,-10,-10");
        props.setProperty("obstacle.3", "0,0,5,5");
        writeProperties(configFile, props);

        WorldConfig config = new WorldConfig(configFile.toString());
        assertEquals(3, config.getObstacles().size());
    }

    @Test
    void loadObstacles_nonObstacleKeysIgnored() throws Exception {
        Properties props = buildDefaultProps();
        props.setProperty("obstacle.1", "10,20,30,40");
        props.setProperty("some.other.key", "irrelevant");
        writeProperties(configFile, props);

        WorldConfig config = new WorldConfig(configFile.toString());
        assertEquals(1, config.getObstacles().size());
    }

    // formatObstacleCoordsToPosition

    @Test
    void formatObstacleCoordsToPosition_validInput_returnsTwoPositions() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        List<Position> positions = config.formatObstacleCoordsToPosition("10,20,30,40");

        assertEquals(2, positions.size());
    }

    @Test
    void formatObstacleCoordsToPosition_firstPositionCorrect() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        List<Position> positions = config.formatObstacleCoordsToPosition("10,20,30,40");

        assertEquals(10, positions.get(0).getX());
        assertEquals(20, positions.get(0).getY());
    }

    @Test
    void formatObstacleCoordsToPosition_secondPositionCorrect() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        List<Position> positions = config.formatObstacleCoordsToPosition("10,20,30,40");

        assertEquals(30, positions.get(1).getX());
        assertEquals(40, positions.get(1).getY());
    }

    @Test
    void formatObstacleCoordsToPosition_negativeCoords_parsedCorrectly() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        List<Position> positions = config.formatObstacleCoordsToPosition("-10,-20,-30,-40");

        assertEquals(-10, positions.get(0).getX());
        assertEquals(-20, positions.get(0).getY());
        assertEquals(-30, positions.get(1).getX());
        assertEquals(-40, positions.get(1).getY());
    }

    @Test
    void formatObstacleCoordsToPosition_tooFewCoords_throwsIllegalArgumentException() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        assertThrows(IllegalArgumentException.class,
                () -> config.formatObstacleCoordsToPosition("10,20,30"));
    }

    @Test
    void formatObstacleCoordsToPosition_tooManyCoords_throwsIllegalArgumentException() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        assertThrows(IllegalArgumentException.class,
                () -> config.formatObstacleCoordsToPosition("10,20,30,40,50"));
    }

    @Test
    void formatObstacleCoordsToPosition_emptyString_throwsException() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        assertThrows(Exception.class,
                () -> config.formatObstacleCoordsToPosition(""));
    }

    @Test
    void formatObstacleCoordsToPosition_nonNumericValue_throwsNumberFormatException() throws Exception {
        WorldConfig config = new WorldConfig(configFile.toString());
        assertThrows(NumberFormatException.class,
                () -> config.formatObstacleCoordsToPosition("a,b,c,d"));
    }
}