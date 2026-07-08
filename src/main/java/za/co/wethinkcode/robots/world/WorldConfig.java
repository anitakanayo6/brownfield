package za.co.wethinkcode.robots.world;

import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class WorldConfig {
    private int width, height, visibility;
    private int shieldRepairTime, reloadTime, maxShieldStrength;
    private List<Obstacle> obstacles = new ArrayList<>();

    public WorldConfig(String filePath) throws Exception {
        Properties props = new Properties();

        try (FileInputStream fis = new FileInputStream(filePath)) {
            props.load(fis);
        }

        this.width = Integer.parseInt(props.getProperty("world.width"));
        this.height = Integer.parseInt(props.getProperty("world.height"));
        this.visibility = Integer.parseInt(props.getProperty("visibility"));
        this.shieldRepairTime = Integer.parseInt(props.getProperty("shield.repair.time"));
        this.reloadTime = Integer.parseInt(props.getProperty("reload.time"));
        this.maxShieldStrength = Integer.parseInt(props.getProperty("max.shield.strength"));
        this.obstacles = loadObstacles(props);
    }
    public List<Obstacle> loadObstacles(Properties props) {
        props.stringPropertyNames().stream()
                .filter(key -> key.startsWith("obstacle."))
                .forEach(key -> {
                    List<Position> coords = formatObstacleCoordsToPosition(props.getProperty(key));
                    if (key.contains("mountain")) {
                        obstacles.add(new Obstacle(coords.get(0), coords.get(1),Obstacle.Type.MOUNTAIN));
                    } else if (key.contains("pit")) {
                        obstacles.add(new Obstacle(coords.get(0), coords.get(1),Obstacle.Type.PIT));
                    } else if (key.contains("lake")) {
                        obstacles.add(new Obstacle(coords.get(0), coords.get(1),Obstacle.Type.LAKE));
                    }else {obstacles.add(new Obstacle(coords.get(0), coords.get(1)));}
                });

        return obstacles;
    }

    public List<Position> formatObstacleCoordsToPosition(String arg) {
        String[] listOfCoords = arg.split(",");

        if (listOfCoords.length != 4) {
            throw new IllegalArgumentException("Invalid obstacle format (expected x1,y1,x2,y2): " + arg);
        }

        ArrayList<Position> listOfPositions = new ArrayList<>();

        listOfPositions.add(new Position(Integer.parseInt(listOfCoords[0].trim()), Integer.parseInt(listOfCoords [1].trim())));
        listOfPositions.add(new Position(Integer.parseInt(listOfCoords[2].trim()), Integer.parseInt(listOfCoords[3].trim())));

        return listOfPositions;
    }

    public List<Obstacle> getObstacles() {
        return obstacles;
    }

    public int getHeight() {
        return height;
    }

    public int getMaxShieldStrength() {
        return maxShieldStrength;
    }

    public int getReloadTime() {
        return reloadTime;
    }

    public int getShieldRepairTime() {
        return shieldRepairTime;
    }

    public int getVisibility() {
        return visibility;
    }

    public int getWidth() {
        return width;
    }


}