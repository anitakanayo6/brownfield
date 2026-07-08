package za.co.wethinkcode.robots.server.commands;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import java.util.LinkedHashMap;
import java.util.Map;

    public class LaunchCommand implements Command {
        private final String name;
        private final String[] args;

        public LaunchCommand(String name, String[] args) {
            this.name = name;
            this.args = args;
        }

        @Override
        public Response execute(Robot robot, World world) {
            if (args == null || args.length < 3)
                return Response.error("Could not parse arguments");

            String make = args[0];
            int maxShields = Math.max(0, Math.min(Integer.parseInt(args[1]), world.getMaxShieldStrength()));
            int maxShots   = Math.max(0, Integer.parseInt(args[2]));

            if (world.nameTaken(name))
                return Response.error("Too many of you in this world");

            Robot newRobot = new Robot(name, make, maxShields, maxShots);

            boolean added = world.addRobot(name, newRobot);

            if (!added) {
                return Response.error("No more space in this world"); // was returning too many of you and the addRobot return false because the world is full
            }

            Map<String, Object> data = new LinkedHashMap<>();
            data.put("position",   new int[]{newRobot.getX(), newRobot.getY()});
            data.put("visibility", world.getVisibility());
            data.put("reload",     world.getReloadTime());
            data.put("repair",     world.getShieldRepairTime());
            data.put("shields",    maxShields);
            return new Response("OK", data, newRobot.stateMap());

        }
    }
