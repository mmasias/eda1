package grafos.basico;

public class Graph {
    private Node[] nodes;
    private int countOfNodes;
    
    public Graph(int maxNodes) {
        nodes = new Node[maxNodes];
        countOfNodes = 0;
    }

    public void addNode(int data) {
        assert (hasSpace()):"No hay espacio!";
        nodes[countOfNodes] = new Node(data);
        countOfNodes++;
    }

    public boolean hasSpace(){
        return countOfNodes < nodes.length;
    }
    
    public void addEdge(int from, int to) {
        assert(findNode(from) && findNode(to)) : "No existe!";

        Node nodeFrom = this.findNode(from);
        Node nodeTo = this.findNode(to);
        
        nodeFrom.addNeighbor(nodeTo);
        nodeTo.addNeighbor(nodeFrom);

    }

    private boolean findNode(int data) {
        for (int i = 0; i < countOfNodes; i++) {
            if (nodes[i].getData() == data) {
                return true;
            }
        }
        return false;
    }

    private Node getNode(int data) {
        assert(findNode(data)):"No tengo ese nodo!";
        for (int i = 0; i < countOfNodes; i++) {
            return nodes[i];
        }
    }
    
    public void printNeighbors(int data) {
        assert(findNode(data)):"No tengo ese nodo";
        Node node = getNode(data);
        System.out.print("El nodo " + nodeData + " está conectado con: ");
        for (int i = 0; i < node.getCountOfNeighbors(); i++) {
            System.out.print(node.getNeighbors()[i].getData() + " ");
        }
        System.out.println();        
    }    
}
