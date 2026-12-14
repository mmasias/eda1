package grafos.extendido02;

public class Graph {
    private Station[] stations;
    private int countOfStations;
    private Connection[] connections;
    private int countOfConnections;

    public Graph(int maxStations, int maxConnections) {
        stations = new Station[maxStations];
        countOfStations = 0;
        connections = new Connection[maxConnections];
        countOfConnections = 0;
    }

    public void addStation(String name, int line) {
        assert countOfStations < stations.length : "No caben más estaciones";
        assert !hasStation(name, line) : name + " L" + line + " ya existe";
        stations[countOfStations] = new Station(name, line);
        countOfStations++;
    }

    public void addConnection(String fromName, int fromLine, String toName, int toLine, int time, int direction) {
        assert countOfConnections < connections.length : "No caben más conexiones";
        Station from = findStation(fromName, fromLine);
        Station to = findStation(toName, toLine);
        Connection connection = new Connection(from, to, time, direction);

        connections[countOfConnections] = connection;
        countOfConnections++;
        from.addConnection(connection);
        to.addConnection(connection);
    }

    public void addConnection(String fromName, int fromLine, String toName, int toLine, int time) {
        addConnection(fromName, fromLine, toName, toLine, time, Connection.DOBLE_SENTIDO);
    }

    private boolean hasStation(String name, int line) {
        for (int i = 0; i < countOfStations; i++) {
            if (stations[i].getName().equals(name) && stations[i].getLine() == line) {
                return true;
            }
        }
        return false;
    }

    private Station findStation(String name, int line) {
        assert hasStation(name, line) : "No existe la estación " + name + " L" + line;
        int i = 0;
        while (!(stations[i].getName().equals(name) && stations[i].getLine() == line)) {
            i++;
        }
        return stations[i];
    }

    private int findStationIndex(Station station) {
        int i = 0;
        while (stations[i] != station) {
            i++;
        }
        return i;
    }

    public void printConnections(String name, int line) {
        Station station = findStation(name, line);
        System.out.print(station + " está conectada con: ");
        for (int i = 0; i < station.getCountOfConnections(); i++) {
            Connection connection = station.getConnections()[i];
            Station other = connection.otherEnd(station);
            String mark = "";
            if (!connection.canCrossFrom(station)) {
                mark = " [solo de llegada]";
            }
            System.out.print(other + " (" + connection.getTime() + " min)" + mark + "  ");
        }
        System.out.println();
    }

    public void printAllConnections() {
        for (int i = 0; i < countOfConnections; i++) {
            System.out.println("  " + connections[i]);
        }
    }

    public String findPath(String fromName, int fromLine, String toName, int toLine) {
        Station start = findStation(fromName, fromLine);
        Station end = findStation(toName, toLine);
        assert start != end : "Origen y destino coinciden";

        Station[] stack = new Station[countOfStations];
        int stackSize = 0;
        boolean[] visited = new boolean[countOfStations];
        Connection[] arrivedBy = new Connection[countOfStations];

        stack[stackSize] = start;
        stackSize++;
        visited[findStationIndex(start)] = true;

        boolean found = false;
        while (stackSize > 0 && !found) {
            stackSize--;
            Station current = stack[stackSize];

            for (int i = 0; i < current.getCountOfConnections() && !found; i++) {
                Connection connection = current.getConnections()[i];
                if (connection.canCrossFrom(current)) {
                    Station neighbor = connection.otherEnd(current);
                    int neighborIndex = findStationIndex(neighbor);
                    if (!visited[neighborIndex]) {
                        visited[neighborIndex] = true;
                        stack[stackSize] = neighbor;
                        stackSize++;
                        arrivedBy[neighborIndex] = connection;
                        if (neighbor == end) {
                            found = true;
                        }
                    }
                }
            }
        }

        if (!found) {
            return "No hay ruta disponible de " + start + " a " + end;
        }

        Station[] path = new Station[countOfStations];
        int pathLength = 0;
        int totalTime = 0;

        Station current = end;
        path[pathLength] = current;
        pathLength++;
        while (current != start) {
            Connection connection = arrivedBy[findStationIndex(current)];
            totalTime = totalTime + connection.getTime();
            current = connection.otherEnd(current);
            path[pathLength] = current;
            pathLength++;
        }

        String route = "Ruta de " + start + " a " + end + ": ";
        for (int i = pathLength - 1; i > 0; i--) {
            route = route + path[i];
            if (path[i].getLine() != path[i - 1].getLine()) {
                route = route + " -> TRANSBORDO -> ";
            } else {
                route = route + " -> ";
            }
        }
        route = route + end + " > Tiempo total: " + totalTime + " minutos";
        return route;
    }
}
