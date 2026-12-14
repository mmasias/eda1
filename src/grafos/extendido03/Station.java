package grafos.extendido03;

public class Station {
    private String name;
    private int line;

    public Station(String name, int line) {
        this.name = name;
        this.line = line;
    }

    public String getName() {
        return name;
    }

    public int getLine() {
        return line;
    }

    @Override
    public String toString() {
        return name + " L" + line;
    }
}
