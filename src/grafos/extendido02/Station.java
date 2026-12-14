package grafos.extendido02;

public class Station {
    private static final int MAX_CONNECTIONS = 10;

    private String name;
    private int line;
    private Connection[] connections;
    private int countOfConnections;

    public Station(String name, int line) {
        this.name = name;
        this.line = line;
        this.connections = new Connection[MAX_CONNECTIONS];
        this.countOfConnections = 0;
    }

    public String getName() {
        return name;
    }

    public int getLine() {
        return line;
    }

    public void addConnection(Connection connection) {
        assert hasSpace() : "La estación " + this + " no admite más conexiones";
        connections[countOfConnections] = connection;
        countOfConnections++;
    }

    public boolean hasSpace() {
        return countOfConnections < MAX_CONNECTIONS;
    }

    public Connection[] getConnections() {
        return connections;
    }

    public int getCountOfConnections() {
        return countOfConnections;
    }

    @Override
    public String toString() {
        return name + " L" + line;
    }
}
