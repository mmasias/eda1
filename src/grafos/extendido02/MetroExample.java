package grafos.extendido02;

public class MetroExample {
    public static void main(String[] args) {
        Graph metro = new Graph(20, 20);

        metro.addStation("Opera", 1);
        metro.addStation("Callao", 1);
        metro.addStation("Sol", 1);
        metro.addStation("Tribunal", 1);
        metro.addStation("Bilbao", 1);

        metro.addConnection("Opera", 1, "Callao", 1, 4);
        metro.addConnection("Callao", 1, "Sol", 1, 2);
        metro.addConnection("Sol", 1, "Tribunal", 1, 2);
        metro.addConnection("Tribunal", 1, "Bilbao", 1, 3);

        metro.addStation("Noviciado", 2);
        metro.addStation("Tribunal", 2);
        metro.addStation("Quevedo", 2);
        metro.addStation("Canal", 2);

        metro.addConnection("Noviciado", 2, "Tribunal", 2, 5);
        metro.addConnection("Tribunal", 2, "Quevedo", 2, 5);
        metro.addConnection("Quevedo", 2, "Canal", 2, 4);

        metro.addStation("Sol", 3);
        metro.addStation("Moncloa", 3);
        metro.addStation("Ventura", 3);
        metro.addStation("PlazaEspaña", 3);

        metro.addConnection("Moncloa", 3, "Ventura", 3, 5);
        metro.addConnection("Ventura", 3, "Sol", 3, 4);
        metro.addConnection("Sol", 3, "PlazaEspaña", 3, 3);

        metro.addStation("PlazaEspaña", 2);
        metro.addConnection("Noviciado", 2, "PlazaEspaña", 2, 3);

        metro.addConnection("Sol", 1, "Sol", 3, 4);
        metro.addConnection("Tribunal", 1, "Tribunal", 2, 3);
        metro.addConnection("PlazaEspaña", 3, "PlazaEspaña", 2, 2, Connection.HACIA_B);

        System.out.println("Conexiones de la red:");
        metro.printAllConnections();

        System.out.println("Conexiones por estación:");
        metro.printConnections("Sol", 1);
        metro.printConnections("Tribunal", 2);
        metro.printConnections("PlazaEspaña", 3);
        metro.printConnections("PlazaEspaña", 2);

        System.out.println("Búsqueda de rutas:");
        System.out.println(metro.findPath("Opera", 1, "Callao", 1));
        System.out.println(metro.findPath("Callao", 1, "Noviciado", 2));
        System.out.println(metro.findPath("Noviciado", 2, "Callao", 1));
        System.out.println(metro.findPath("Moncloa", 3, "Bilbao", 1));
        System.out.println(metro.findPath("Moncloa", 3, "Noviciado", 2));
        System.out.println(metro.findPath("Noviciado", 2, "Moncloa", 3));
    }
}
