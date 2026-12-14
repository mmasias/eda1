# Grafos > el metro: ¿dónde vive la distancia?

## ¿Por qué?

[`basico02`](/src/grafos/basico02/) responde a "¿hay camino entre dos nodos?". En una red de metro esa pregunta se queda corta: se quiere saber **por dónde** ir y **cuánto** se tarda. Eso obliga a guardar un dato nuevo (el tiempo entre estaciones) y a decidir dónde guardarlo.

Esa decisión parece un detalle de implementación, pero cambia la forma del nodo, la forma del algoritmo y, llevada al extremo, la estructura entera: de nodos que se conocen entre sí a una tabla.

## ¿Qué?

<div align=center>

|![](/images/temario/004-grafos/grafoExtendido03.svg)|
|:-:|
|[Código fuente en PlantUML](grafoExtendido03.puml)|

</div>

El modelo tiene tres decisiones:

<div align=center>

|Elemento|Se modela como|Por qué|
|-|-|-|
|Estación|Un nodo **por estación y línea**: `Sol L1` y `Sol L3` son nodos distintos|Así el cambio de línea tiene dónde representarse|
|Tramo|Una arista con su tiempo en minutos|Es el dato que se quiere sumar|
|Transbordo|Una arista entre dos nodos de la misma estación (línea discontinua)|Cambiar de andén cuesta tiempo, igual que un tramo|

</div>

La red tiene un **ciclo**: Sol - Tribunal - Noviciado - Plaza de España - Sol. Entre algunas estaciones hay, por tanto, más de una ruta y no todas tardan lo mismo.

## ¿Para qué?

El mismo esquema (nodos, aristas con un coste, búsqueda de una ruta) sirve para cualquier red en la que moverse cuesta algo: carreteras con kilómetros, una red de ordenadores con latencias, tareas con dependencias y duraciones. Lo que se aprende aquí sobre dónde guardar el coste se aplica igual en todas ellas.

## ¿Cómo?

Cinco pasos. Cada uno resuelve una limitación del anterior:

<div align=center>

|Paso|Qué se hace|Código|
|:-:|-|-|
|1|Buscar una ruta con una pila, un array de visitados y un array de predecesores|[extendido](/src/grafos/extendido/)|
|2|Preguntarse de quién es la distancia|[extendido](/src/grafos/extendido/)|
|3|Separar dos tipos de nodo: estación y conexión|[extendido02](/src/grafos/extendido02/)|
|4|Adaptar la búsqueda a los dos tipos de nodo|[extendido02](/src/grafos/extendido02/)|
|5|Sacar las conexiones de los nodos: la matriz de adyacencia|[extendido03](/src/grafos/extendido03/)|

</div>

Las tres versiones construyen la misma red y lanzan las mismas seis consultas, así que sus salidas se pueden comparar línea a línea.

### Paso 1. Buscar una ruta

Cada nodo guarda su dato y, en dos arrays, a sus vecinos y el tiempo hasta cada uno:

```java
public class Node {
    private String stationName;
    private int line;
    private Node[] neighbors;
    private int[] times;
    private int countOfNeighbors;
    ...
}
```

La búsqueda es en profundidad (DFS) y usa tres estructuras:

<div align=center>

|Estructura|Para qué|
|-|-|
|`Node[] stack`|Estaciones descubiertas pendientes de explorar|
|`boolean[] visited`|Estaciones que ya han entrado en la pila: evita dar vueltas al ciclo|
|`Node[] predecessor`|Desde qué estación se llegó a cada una: permite reconstruir la ruta al final|

</div>

```java
while (stackSize > 0 && !found) {
    stackSize--;
    Node current = stack[stackSize];

    for (int i = 0; i < current.getCountOfNeighbors() && !found; i++) {
        Node neighbor = current.getNeighbors()[i];
        int neighborIndex = findNodeIndex(neighbor);

        if (!visited[neighborIndex]) {
            visited[neighborIndex] = true;
            stack[stackSize] = neighbor;
            stackSize++;
            predecessor[neighborIndex] = current;
            timeToReach[neighborIndex] = current.getTimes()[i];
            if (neighbor == end) {
                found = true;
            }
        }
    }
}
```

Una estación se marca como visitada **al apilarla**, no al sacarla. Así cada estación entra en la pila como mucho una vez y un array de tamaño igual al número de estaciones basta. Si se marcase al sacarla, la misma estación podría apilarse varias veces (una por cada vecino que la descubre) y la pila podría desbordarse.

Traza de `Callao L1` a `Noviciado L2`. Los vecinos se recorren en el orden en que se añadieron los tramos:

<div align=center>

|Paso|Saca|Apila (predecesor)|Pila al terminar el paso (tope a la derecha)|
|:-:|-|-|-|
|0|-|Callao L1|`[Callao L1]`|
|1|Callao L1|Opera L1, Sol L1 (Callao L1)|`[Opera L1, Sol L1]`|
|2|Sol L1|Tribunal L1, Sol L3 (Sol L1). Callao L1 ya está visitada|`[Opera L1, Tribunal L1, Sol L3]`|
|3|Sol L3|Ventura L3, PlazaEspaña L3 (Sol L3)|`[Opera L1, Tribunal L1, Ventura L3, PlazaEspaña L3]`|
|4|PlazaEspaña L3|PlazaEspaña L2 (PlazaEspaña L3)|`[Opera L1, Tribunal L1, Ventura L3, PlazaEspaña L2]`|
|5|PlazaEspaña L2|Noviciado L2 (PlazaEspaña L2): **es el destino**|-|

</div>

La ruta se reconstruye **hacia atrás**, desde el destino, siguiendo los predecesores:

```java
Node current = end;
while (current != start) {
    path[pathLength] = current;
    int currentIndex = findNodeIndex(current);
    times[pathLength] = timeToReach[currentIndex];
    current = predecessor[currentIndex];
    pathLength++;
}
```

```
Ruta de Callao L1 a Noviciado L2: Callao L1 -> Sol L1 -> TRANSBORDO -> Sol L3 -> PlazaEspaña L3 -> TRANSBORDO -> PlazaEspaña L2 -> Noviciado L2 > Tiempo total: 14 minutos
```

Hay una ruta más rápida: por Tribunal se tarda **12 minutos**. `Tribunal L1` estuvo en la pila desde el paso 2, pero la DFS sigue siempre por lo último que apiló. **La DFS encuentra una ruta, no la más corta**: el tiempo no interviene en ninguna decisión del algoritmo, solo se suma al final.

### Paso 2. ¿De quién es la distancia?

"Sol está a 2 minutos de Callao" no describe a Sol ni a Callao: describe **el tramo** entre las dos. Sin embargo, en este modelo el tiempo vive dentro de los nodos. Eso tiene tres consecuencias:

1. **Se guarda dos veces.** Al crear un tramo, cada extremo apunta un 2 por su cuenta:

    ```java
    nodeFrom.addNeighbor(nodeTo, time);
    nodeTo.addNeighbor(nodeFrom, time);
    ```

    Si alguien actualiza solo uno, la red queda incoherente: Sol está a 2 de Callao, pero Callao está a 5 de Sol.

2. **Se guarda en arrays paralelos.** `neighbors[i]` y `times[i]` solo están relacionados porque comparten el índice `i`. Un error al insertar o borrar en uno de los dos los desalinea y nada falla: simplemente los tiempos pasan a ser de otro vecino.

3. **El algoritmo hereda el problema.** La búsqueda necesita también dos arrays paralelos, `predecessor[]` y `timeToReach[]`, para recordar de dónde se vino y cuánto costó.

Si el tiempo es del tramo, el tramo debería existir como algo propio.

### Paso 3. Dos tipos de nodo: estación y conexión

La red pasa a tener dos tipos de nodo. Una estación solo se conecta con conexiones y una conexión solo con estaciones:

<div align=center>

|![](/images/temario/004-grafos/metroDosTiposDeNodo.svg)|
|:-:|
|Zona del ciclo. [Código fuente en PlantUML](metroDosTiposDeNodo.puml)|

</div>

```java
public class Station {
    private String name;
    private int line;
    private Connection[] connections;
    private int countOfConnections;
    ...
}

public class Connection {
    private Station a;
    private Station b;
    private int time;
    private int direction;
    ...
}
```

<div align=center>

|Estación|Conexión|
|-|-|
|Número **variable** de conexiones: Sol L1 tiene tres, Bilbao L1 una|**Exactamente dos** extremos, en dos campos fijos|
|Guarda su dato: nombre y línea|Guarda el dato del tramo: tiempo y sentido|
|Conoce todas las conexiones en las que participa|Sabe cuál es el otro extremo y si se puede cruzar|

</div>

La regla "una estación solo se conecta con conexiones" no necesita ninguna comprobación: la imponen los tipos. `Station` solo puede guardar `Connection` y `Connection` solo puede guardar `Station`.

El tiempo existe ahora **una sola vez**. La conexión se crea una vez y se registra en sus dos estaciones:

```java
Connection connection = new Connection(from, to, time, direction);

connections[countOfConnections] = connection;
countOfConnections++;
from.addConnection(connection);
to.addConnection(connection);
```

Como la conexión es un objeto, puede tener sus propios datos sin tocar las estaciones. Aquí se aprovecha para el **sentido**:

```java
public static final int HACIA_A = -1;
public static final int DOBLE_SENTIDO = 0;
public static final int HACIA_B = 1;
```

En la red, el transbordo de Plaza de España es un pasillo de sentido único, de L3 a L2:

```java
metro.addConnection("PlazaEspaña", 3, "PlazaEspaña", 2, 2, Connection.HACIA_B);
```

### Paso 4. La búsqueda con dos tipos de nodo

Desde una estación ya no se llega directamente a otra estación: hay que **atravesar una conexión**. La conexión responde a dos preguntas:

```java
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
```

Cada estación guarda **todas** sus conexiones, también las que no puede cruzar. Quien decide si se puede pasar es la conexión, no la estación.

El bucle de la búsqueda apenas cambia:

```java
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
```

La diferencia está en lo que se recuerda de cada estación: ya no el predecesor y el tiempo por separado, sino **la conexión por la que se llegó** (`Connection[] arrivedBy`). De ella salen las dos cosas:

```java
while (current != start) {
    Connection connection = arrivedBy[findStationIndex(current)];
    totalTime = totalTime + connection.getTime();
    current = connection.otherEnd(current);
    ...
}
```

Los dos arrays paralelos del paso 1 (`predecessor[]` y `timeToReach[]`) se convierten en uno. El cambio de modelo no solo ordena los datos: también simplifica el algoritmo.

El pasillo de sentido único cambia las rutas que lo necesitan en el sentido prohibido. `Noviciado L2 -> Moncloa L3` pasa de 17 a 23 minutos, porque ya no puede subir de L2 a L3 por Plaza de España y tiene que dar la vuelta por Tribunal. Al listar las conexiones de una estación, el programa lo indica:

```
PlazaEspaña L2 está conectada con: Noviciado L2 (3 min)  PlazaEspaña L3 (2 min) [solo de llegada]
```

### Paso 5. La matriz de adyacencia

El paso 3 sacó el tiempo del nodo y lo llevó a la conexión. El paso siguiente es sacar **todas** las conexiones de los nodos y guardarlas en un único sitio: una tabla en la que `times[i][j]` es el tiempo para ir de la estación `i` a la `j`.

La estación se queda solo con su dato:

```java
public class Station {
    private String name;
    private int line;
    ...
}
```

El grafo guarda las estaciones en un array (la posición es su identidad) y las conexiones en la matriz. Una celda sin conexión vale `SIN_CONEXION`:

```java
public static final int SIN_CONEXION = -1;
...
times = new int[maxStations][maxStations];
for (int i = 0; i < maxStations; i++) {
    for (int j = 0; j < maxStations; j++) {
        times[i][j] = SIN_CONEXION;
    }
}
```

El sentido ya no es un dato: **es la posición**. `times[a][b]` es "de a a b" y `times[b][a]` es "de b a a":

```java
if (direction == DOBLE_SENTIDO || direction == HACIA_B) {
    times[a][b] = time;
}
if (direction == DOBLE_SENTIDO || direction == HACIA_A) {
    times[b][a] = time;
}
```

En la búsqueda, los vecinos de una estación son las celdas ocupadas de su fila. Las estaciones son índices, así que la pila, los visitados y los predecesores son arrays de enteros:

```java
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
```

Para reconstruir la ruta basta con el predecesor: el tiempo se lee de la matriz, `times[previous][current]`.

La matriz de la red completa:

```
      0  1  2  3  4  5  6  7  8  9 10 11 12 13
  0   .  4  .  .  .  .  .  .  .  .  .  .  .  .   Opera L1
  1   4  .  2  .  .  .  .  .  .  .  .  .  .  .   Callao L1
  2   .  2  .  2  .  .  .  .  .  4  .  .  .  .   Sol L1
  3   .  .  2  .  3  .  3  .  .  .  .  .  .  .   Tribunal L1
  4   .  .  .  3  .  .  .  .  .  .  .  .  .  .   Bilbao L1
  5   .  .  .  .  .  .  5  .  .  .  .  .  .  3   Noviciado L2
  6   .  .  .  3  .  5  .  5  .  .  .  .  .  .   Tribunal L2
  7   .  .  .  .  .  .  5  .  4  .  .  .  .  .   Quevedo L2
  8   .  .  .  .  .  .  .  4  .  .  .  .  .  .   Canal L2
  9   .  .  4  .  .  .  .  .  .  .  .  4  3  .   Sol L3
 10   .  .  .  .  .  .  .  .  .  .  .  5  .  .   Moncloa L3
 11   .  .  .  .  .  .  .  .  .  4  5  .  .  .   Ventura L3
 12   .  .  .  .  .  .  .  .  .  3  .  .  .  2   PlazaEspaña L3
 13   .  .  .  .  .  3  .  .  .  .  .  .  .  .   PlazaEspaña L2
Celdas ocupadas: 27 de 196 (86% vacías)
```

Es simétrica salvo en un punto: la fila 12 tiene un 2 en la columna 13, pero la fila 13 no tiene nada en la columna 12. Es el pasillo de sentido único.

<div align=center>

|Se gana|Se paga|
|-|-|
|Código más corto: sin objetos nodo con arrays de vecinos|La identidad de una estación es un índice: hay que traducir nombre a índice y de vuelta|
|"¿Están conectadas i y j?" se responde en O(1)|Obtener los vecinos es recorrer una fila entera: O(V) por estación, O(V²) la búsqueda completa, frente a O(V+E) con listas|
|El sentido sale de la posición, sin campo propio|Las llegadas a una estación están en su **columna**, no en su fila: la fila 13 no muestra el pasillo|
|El tiempo existe una sola vez por sentido|En esta red, el 86% de las celdas están vacías|

</div>

La matriz compensa cuando la red es **densa** (casi todos conectados con casi todos) o cuando la pregunta frecuente es "¿están conectados?". Una red de metro es lo contrario: cada estación tiene dos o tres conexiones.

### Las tres versiones, frente a frente

<div align=center>

|Consulta|extendido|extendido02|extendido03|La más rápida|
|-|:-:|:-:|:-:|:-:|
|Opera L1 -> Callao L1|4|4|4|4|
|Callao L1 -> Noviciado L2|14|14|14|12|
|Noviciado L2 -> Callao L1|14|12|12|12|
|Moncloa L3 -> Bilbao L1|18|18|**28**|18|
|Moncloa L3 -> Noviciado L2|23|23|**17**|17|
|Noviciado L2 -> Moncloa L3|17|23|23|23|

</div>

- Las diferencias entre `extendido` y `extendido02` se deben al pasillo de sentido único, que solo existe a partir de `extendido02`. Con un pasillo de doble sentido, las dos versiones darían exactamente las mismas rutas.
- Las diferencias entre `extendido02` y `extendido03` (en negrita) **no son un error**. Es el mismo algoritmo sobre la misma red, pero la DFS explora los vecinos en el orden en que se le entregan. Con listas, ese orden es el de inserción de las conexiones; con la matriz, es el orden de los índices de la fila. El resultado de una DFS depende de la representación.

En ninguna de las tres versiones la búsqueda garantiza la ruta más rápida.

## ¿Y ahora qué?

> ***2Think:*** Si en el paso 1 se cambia la pila por una **cola**, ¿qué ruta se obtiene de Callao L1 a Noviciado L2? ¿Qué garantiza esa versión: la ruta con menos minutos o la ruta con menos estaciones?
>
> ***2Think:*** Con `HACIA_A` y `HACIA_B`, la misma conexión de sentido único se puede escribir de dos formas: `a <- b` y `b -> a`. ¿Qué problema da eso al comparar conexiones? ¿Cómo se evita con solo dos valores?
>
> ***2Think:*** En `extendido02`, ¿cómo se obtiene la lista de estaciones desde las que se puede **llegar** a PlazaEspaña L2? ¿Y en `extendido03`? ¿Cuál de las dos representaciones lo hace más directo?
>
> ***2Think:*** ¿Qué se ganaría y qué se perdería guardando en la matriz objetos `Connection` (`Connection[][]`) en lugar de minutos (`int[][]`)?

- [Visitas](🚶.md): la búsqueda en profundidad paso a paso sobre grafos más pequeños.
- [Grafos](README.md): volver al tema.

<br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br><br>
