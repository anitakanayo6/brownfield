package za.co.wethinkcode.robots.protocol;

public class Request {
    private final String robotName;
    private final String command;
    private final String[] arguments;

    public Request(String robotName, String command, String[] arguments) {
        this.robotName = robotName;
        this.command = command;
        this.arguments = arguments;
    }

    public String toJson() {
        return Serializer.toJsonReqString(this);
    }

    public String getRobotName() { return robotName; }
    public String getCommand()   { return command; }
    public String[] getArguments() { return arguments; }


}

