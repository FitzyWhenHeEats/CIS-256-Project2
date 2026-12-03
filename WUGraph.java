
package graph;

import dict.HashTable;

public class WUGraph {
    private final HashTable<Object, Vertex> vertices;
    private final HashTable<VertexPair, Edge> edges;
    private final DList<Vertex> vertexList;

    private static class Node<T> {
        private final T item;
        private Node<T> previous;
        private Node<T> next;

        /* Constructs a list node containing an item
         * @param item: the item stored in the node
         * @return none
         */
        private Node(T item) {
            this.item = item;
        }
    }

    private static class DList<T> {
        private Node<T> first;
        private int size;

        /* Adds an item to the front of this list and returns new list node
         * @param item: the item to add
         * @return the new node containing item
         */
        private Node<T> add(T item) {
            Node<T> node = new Node<>(item);
            node.next = first;

            if (first != null) {
                first.previous = node;
            }

            first = node;
            size++;
            return node;
        }

        /* Removes a node from this list and updates the surrounding links
         * @param node: the node to remove
         * @return none
         */
        private void remove(Node<T> node) {
            if (node.previous == null) {
                first = node.next;
            } else {
                node.previous.next = node.next;
            }

            if (node.next != null) {
                node.next.previous = node.previous;
            }

            node.previous = null;
            node.next = null;
            size--;
        }
    }

    private static class Vertex {
        private final Object item;
        private final DList<Edge> adjacencyList = new DList<>();
        private Node<Vertex> listNode;

        /* Constructs an isolated internal vertex representing a specific item
         * @param item: the original object represented by the vertex
         * @return none
         */
        private Vertex(Object item) {
            this.item = item;
        }
    }

    private static class Edge {
        private final Vertex u;
        private final Vertex v;
        private int weight;
        private Node<Edge> nodeU;
        private Node<Edge> nodeV;

        /* Constructs an edge between two vertices with a specified weight
         * @param u: the first endpoint
         * @param v: the second endpoint
         * @param weight: the edge weight
         * @return none
         */
        private Edge(Vertex u, Vertex v, int weight) {
            this.u = u;
            this.v = v;
            this.weight = weight;
        }

        /* Gets the endpoint opposite an incident vertex on this edge
         * @param vertex: one endpoint of this edge
         * @return the oppoosite endpoint of this edge
         */
        private Vertex other(Vertex vertex) {
            return vertex == u ? v : u;
        }
    }

    /* Constructs an empty weighted undirected graph
     * @param none
     * @return none
     */
    public WUGraph() {
        vertices = new HashTable<>();
        edges = new HashTable<>();
        vertexList = new DList<>();
    }

    /* Gets the number of vertices currently in the graph
     * @param none
     * @return number of vertices in graph
     */
    public int vertexCount() {
        return vertexList.size;
    }

    /* Gets the number of undirected edges currently in the graph
     * @param none
     * @return number of edges in graph
     */
    public int edgeCount() {
        return edges.size();
    }

    /* Creates an array containing every original vertex object in the graph
     * @param none
     * @return new array containing all vertices from original array
     */
    public Object[] getVertices() {
        Object[] result = new Object[vertexCount()];
        Node<Vertex> current = vertexList.first;
        int i = 0;

        while (current != null) {
            result[i++] = current.item.item;
            current = current.next;
        }

        return result;
    }

    /* Adds a vertex unless an equal vertex is already present
     * @param vertex the object to add as a vertex
     * @return none
     */
    public void addVertex(Object vertex) {
        if (isVertex(vertex)) {
            return;
        }

        Vertex internal = new Vertex(vertex);
        internal.listNode = vertexList.add(internal);
        vertices.put(vertex, internal);
    }

    /* Tests whether the graph contains a vertex equal to an object
     * @param vertex: object to search for
     * @return true if an equal vertex is present, otherwise false
     */
    public boolean isVertex(Object vertex) {
        return vertices.get(vertex) != null;
    }

    /* Gets a vertex's degree, counting a self-edge once
     * @param vertex: target vertex whose degree is analyzed
     * @return the vertex degree, or 0 if vertex is absent
     */
    public int degree(Object vertex) {
        Vertex internal = vertices.get(vertex);

        if (internal == null) {
            return 0;
        }

        return internal.adjacencyList.size;
    }

    /* Creates a neighbor-and-weight listing for a vertex
     * @param vertex: the vertex whose incident edges are requested
     * @return a new Neighbors object, or null if vertex is absent or isolated
     */
    public Neighbors getNeighbors(Object vertex) {
        Vertex internal = vertices.get(vertex);

        if (internal == null || internal.adjacencyList.size == 0) {
            return null;
        }

        int degree = internal.adjacencyList.size;

        Neighbors result = new Neighbors();
        result.neighborList = new Object[degree];
        result.weightList = new int[degree];

        Node<Edge> current = internal.adjacencyList.first;
        int i = 0;

        while (current != null) {
            Edge edge = current.item;

            result.neighborList[i] = edge.other(internal).item;
            result.weightList[i] = edge.weight;

            i++;
            current = current.next;
        }

        return result;
    }

    /* Adds or updates an edge between two vertices, if both exist
     * @param u: first endpoint of the undirected edge
     * @param v: second endpoint of the undirected edge
     * @param weight: the weight to assign to the edge
     * @return none
     */
    public void addEdge(Object u, Object v, int weight) {
        Vertex first = vertices.get(u);
        Vertex second = vertices.get(v);

        if (first == null || second == null) {
            return;
        }

        VertexPair pair = new VertexPair(first.item, second.item);
        Edge edge = edges.get(pair);

        if (edge != null) {
            edge.weight = weight;
            return;
        }

        edge = new Edge(first, second, weight);
        edge.nodeU = first.adjacencyList.add(edge);

        if (first != second) {
            edge.nodeV = second.adjacencyList.add(edge);
        }

        edges.put(pair, edge);
    }

    /* Tests whether an edge connects two vertices
     * @param u: one endpoint to search from
     * @param v: the other endpoint to search for
     * @return true if the edge exists, otherwise false
     */
    public boolean isEdge(Object u, Object v) {
        return edges.get(new VertexPair(u, v)) != null;
    }

    /* Gets the weight of an edge between two vertices
     * @param u: one endpoint of the edge
     * @param v: the other endpoint of the edge
     * @return the edge weight, or 0 if edge doesn't exist
     */
    public int weight(Object u, Object v) {
        Edge edge = edges.get(new VertexPair(u, v));

        if (edge == null) {
            return 0;
        }

        return edge.weight;
    }

    /* Removes the edge between two vertices when that edge exists
     * @param u: one endpoint of the edge
     * @param v: the other endpoint of the edge
     * @return none
     */
    public void removeEdge(Object u, Object v) {
        Edge edge = edges.remove(new VertexPair(u, v));

        if (edge == null) {
            return;
        }

        edge.u.adjacencyList.remove(edge.nodeU);

        if (edge.nodeV != null) {
            edge.v.adjacencyList.remove(edge.nodeV);
        }
    }

    /* Removes a vertex and every edge incident to it if the vertex exists
     * @param vertex: vertex object to remove
     * @return none
     */
    public void removeVertex(Object vertex) {
        Vertex internal = vertices.get(vertex);

        if (internal == null) {
            return;
        }

        while (internal.adjacencyList.first != null) {
            Edge edge = internal.adjacencyList.first.item;
            removeEdge(edge.u.item, edge.v.item);
        }

        vertexList.remove(internal.listNode);
        vertices.remove(internal.item);
    }
}
