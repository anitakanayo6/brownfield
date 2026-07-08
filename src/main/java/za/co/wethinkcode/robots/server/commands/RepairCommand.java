package za.co.wethinkcode.robots.server.commands;

import za.co.wethinkcode.robots.protocol.Response;
import za.co.wethinkcode.robots.server.robot.Robot;
import za.co.wethinkcode.robots.world.World;
import java.util.Map;

public class RepairCommand implements Command {

    @Override
    public Response execute(Robot robot, World world) {
        robot.startRepair();


        // once timing is confirmed
        try { Thread.sleep(world.getShieldRepairTime()*1000L); } catch (Exception ignored) {}

        robot.repairFull();
        return Response.ok(Map.of("message","Done"), robot.stateMap());
    }
}