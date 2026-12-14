package grafos.extendido03;

public class Graph {
    public static final int SIN_CONEXION = -1;

    public static final int HACIA_A = -1;
    public static final int DOBLE_SENTIDO = 0;
    public static final int HACIA_B = 1;

    private Station[] stations;
    private int countOfStations;
    private int[][] times;

    public Graph(int maxStations) {
        stations = new Station[maxStations];
        countOfStations = 0;
        times = new int[maxStations][maxStations];
        for (int i = 0; i < maxStations; i++) {
            for (int j = 0; j < maxStations; j++) {
                times[i][j] = SIN_CONEXION;
            }
        }
    }

    public void addStation(String name, int line) {
        assert countOfStations < stations.length : "No caben más estaciones";
        assert !hasStation(name, line) : name + " L" + line + " ya existe";
        stations[countOfStations] = new Station(name, line);
        countOfStations++;
    }

    public void addConnection(String fromName, int fromLine, String toName, int toLine, int time, int direction) {
        int a = findStationIndex(fromName, fromLine);
        int b = findStationIndex(toName, toLine);
        assert a != b : "Una conexión une dos estaciones distintas";
        assert time >= 0 : "El tiempo no puede ser negativo";
        assert direction == HACIA_A || direction == DOBLE_SENTIDO || direction == HACIA_B : "Sentido no válido: " + direction;

        if (direction == DOBLE_SENTIDO || direction == HACIA_B) {
            times[a][b] = time;
        }
        if (direction == DOBLE_SENTIDO || direction == HACIA_A) {
            times[b][a] = time;
        }
    }

    public void addConnection(String fromName, int fromLine, String toName, int toLine, int time) {
        addConnection(fromName, fromLine, toName, toLine, time, DOBLE_SENTIDO);
    }

    private boolean hasStation(String name, int line) {
        for (int i = 0; i < countOfStations; i++) {
            if (stations[i].getName().equals(name) && stations[i].getLine() == line) {
                return true;
            }
        }
        return false;
    }

    private int findStationIndex(String name, int line) {
        assert hasStation(name, line) : "No existe la estación " + name + " L" + line;
        int i = 0;
        while (!(stations[i].getName().equals(name) && stations[i].getLine() == line)) {
            i++;
        }
        return i;
    }

    public void printConnections(String name, int line) {
        int i = findStationIndex(name, line);
        System.out.print(stations[i] + " está conectada con: ");
        for (int j = 0; j < countOfStations; j++) {
            if (times[i][j] != SIN_CONEXION) {
                System.out.print(stations[j] + " (" + times[i][j] + " min)  ");
            }
        }
        System.out.println();
    }

    public void printMatrix() {
        System.out.print("    ");
        for (int j = 0; j < countOfStations; j++) {
            System.out.print(String.format("%3d", j));
        }
        System.out.println();
        for (int i = 0; i < countOfStations; i++) {
            System.out.print(String.format("%3d ", i));
            for (int j = 0; j < countOfStations; j++) {
                if (times[i][j] == SIN_CONEXION) {
                    System.out.print("  .");
                } else {
                    System.out.print(String.format("%3d", times[i][j]));
                }
            }
            System.out.println("   " + stations[i]);
        }

        int occupied = 0;
        for (int i = 0; i < countOfStations; i++) {
            for (int j = 0; j < countOfStations; j++) {
                if (times[i][j] != SIN_CONEXION) {
                    occupied++;
                }
            }
        }
        int cells = countOfStations * countOfStations;
        System.out.println("Celdas ocupadas: " + occupied + " de " + cells
                + " (" + (100 * (cells - occupied) / cells) + "% vacías)");
    }

    public String findPath(String fromName, int fromLine, String toName, int toLine) {
        int start = findStationIndex(fromName, fromLine);
        int end = findStationIndex(toName, toLine);
        assert start != end : "Origen y destino coinciden";

        int[] stack = new int[countOfStations];
        int stackSize = 0;
        boolean[] visited = new boolean[countOfStations];
        int[] predecessor = new int[countOfStations];

        stack[stackSize] = start;
        stackSize++;
        visited[start] = true;

        boolean found = false;
        while (stackSize > 0 && !found) {
            stackSize--;
            int current = stack[stackSize];

            for (int neighbor = 0; neighbor < countOfStations && !found; neighbor++) {
                if (times[current][neighbor] != SIN_CONEXION && !visited[neighbor]) {
                    visited[neighbor] = true;
                    stack[stackSize] = neighbor;
                    stackSize++;
                    predecessor[neighbor] = current;
                    if (neighbor == end) {
                        found = true;
                    }
                }
            }
        }

        if (!found) {
            return "No hay ruta disponible de " + stations[start] + " a " + stations[end];
        }

        int[] path = new int[countOfStations];
        int pathLength = 0;
        int totalTime = 0;

        int current = end;
        path[pathLength] = current;
        pathLength++;
        while (current != start) {
            int previous = predecessor[current];
            totalTime = totalTime + times[previous][current];
            current = previous;
            path[pathLength] = current;
            pathLength++;
        }

        String route = "Ruta de " + stations[start] + " a " + stations[end] + ": ";
        for (int i = pathLength - 1; i > 0; i--) {
            route = route + stations[path[i]];
            if (stations[path[i]].getLine() != stations[path[i - 1]].getLine()) {
                route = route + " -> TRANSBORDO -> ";
            } else {
                route = route + " -> ";
            }
        }
        route = route + stations[end] + " > Tiempo total: " + totalTime + " minutos";
        return route;
    }
}
