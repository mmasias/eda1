package grafos.extendido02;

public class Connection {
    public static final int HACIA_A = -1;
    public static final int DOBLE_SENTIDO = 0;
    public static final int HACIA_B = 1;

    private Station a;
    private Station b;
    private int time;
    private int direction;

    public Connection(Station a, Station b, int time, int direction) {
        assert a != b : "Una conexión une dos estaciones distintas";
        assert time >= 0 : "El tiempo no puede ser negativo";
        assert direction == HACIA_A || direction == DOBLE_SENTIDO || direction == HACIA_B : "Sentido no válido: " + direction;
        this.a = a;
        this.b = b;
        this.time = time;
        this.direction = direction;
    }

    public int getTime() {
        return time;
    }

    public Station otherEnd(Station from) {
        assert from == a || from == b : from + " no es un extremo de esta conexión";
        if (from == a) {
            return b;
        }
        return a;
    }

    public boolean canCrossFrom(Station from) {
        assert from == a || from == b : from + " no es un extremo de esta conexión";
        if (direction == DOBLE_SENTIDO) {
            return true;
        }
        if (direction == HACIA_B) {
            return from == a;
        }
        return from == b;
    }

    @Override
    public String toString() {
        String arrow = " <-> ";
        if (direction == HACIA_B) {
            arrow = " -> ";
        } else if (direction == HACIA_A) {
            arrow = " <- ";
        }
        return a + arrow + b + " (" + time + " min)";
    }
}
