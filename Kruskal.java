package graphalg;

import graph.*;
import set.*;

public class Kruskal {

  /* Constructs a minimum spanning tree containing every vertex of a graph
   * and a minimum-weight set of edges connecting each connected component.
   * Running time: O(|V| + |E| log |E|).
   * @param g the weighted, undirected graph with MST to be computed
   * @return a new graph containing the original vertices representing MST of original graph
   */

  public static WUGraph minSpanTree(WUGraph g) {
    WUGraph t = new WUGraph();
    Object[] vertices = g.getVertices();
    int numVertices = vertices.length;

    VertexMap ids = new VertexMap(numVertices);
    for (int i = 0; i < numVertices; i++) {
      t.addVertex(vertices[i]);
      ids.put(vertices[i], i);
    }

    int totalDegree = 0;
    for (int i = 0; i < numVertices; i++) {
      totalDegree += g.degree(vertices[i]);
    }

    KEdge[] edges = new KEdge[totalDegree];
    int numEdges = 0;

    for (int i = 0; i < numVertices; i++) {
      Neighbors neigh = g.getNeighbors(vertices[i]);
      if (neigh == null) {
        continue;
      }

      for (int j = 0; j < neigh.neighborList.length; j++) {
        int otherId = ids.get(neigh.neighborList[j]);
        if (i < otherId) {
          edges[numEdges] = new KEdge(i, otherId, neigh.weightList[j]);
          numEdges++;
        }
      }
    }

    mergeSort(edges, numEdges);

    DisjointSets sets = new DisjointSets(numVertices);
    int added = 0;

    for (int k = 0; k < numEdges && added < numVertices - 1; k++) {
      KEdge e = edges[k];
      int root1 = sets.find(e.u);
      int root2 = sets.find(e.v);
      if (root1 != root2) {
        t.addEdge(vertices[e.u], vertices[e.v], e.weight);
        sets.union(root1, root2);
        added++;
      }
    }

    return t;
  }

  /* Sorts the first numberOfEdges entries of an edge array in ascending order
   * @param edges: the array containing the edges to sort
   * @param numberOfEdges: the number of leading array entries to sort
   * @return none
   */
  private static void mergeSort(KEdge[] edges, int numberOfEdges) {

    if (numberOfEdges < 2) {
      return;
    }

    KEdge[] temporaryEdges = new KEdge[numberOfEdges];
    mergeSort(edges, temporaryEdges, 0, numberOfEdges - 1);
  }

  /* Sorts the edge array by weight.
   * @param edges: the array containing the edges to sort
   * @param temporaryEdges: workspace used during merging
   * @param low: the first index of the portion to sort
   * @param high: the last index of the portion to sort
   * @return none
   */
  private static void mergeSort(KEdge[] edges, KEdge[] temporaryEdges,
                                int low, int high) {
    if (low >= high) {
      return;
    }
    int middle = low + (high - low) / 2;

    mergeSort(edges, temporaryEdges, low, middle);
    mergeSort(edges, temporaryEdges, middle + 1, high);
    merge(edges, temporaryEdges, low, middle, high);
  }

  /* Merges two adjacent sorted portions of an edge array into one sorted
   * portion.
   * @param edges: the array whose two sorted portions are merged
   * @param temporaryEdges: workspace used to preserve the portions while they
   *                      are merged
   * @param low: the first index of the portions
   * @param middle: the last index of the first portion
   * @param high: the last index of the second portion
   * @return none
   */
  private static void merge(KEdge[] edges, KEdge[] temporaryEdges, int low,
                            int middle, int high) {
    for (int index = low; index <= high; index++) {
      temporaryEdges[index] = edges[index];
    }

    int firstIndex = low;
    int secondIndex = middle + 1;

    for (int index = low; index <= high; index++) {
      if (firstIndex > middle) {
        edges[index] = temporaryEdges[secondIndex++];
      } else if (secondIndex > high) {
        edges[index] = temporaryEdges[firstIndex++];
      } else if (temporaryEdges[secondIndex].weight <
                 temporaryEdges[firstIndex].weight) {
        edges[index] = temporaryEdges[secondIndex++];
      } else {
        edges[index] = temporaryEdges[firstIndex++];
      }
    }
  }


  private static class KEdge {
    private final int u;
    private final int v;
    private final int weight;

    /* Creates an edge between two vertex identifiers with the given weight.
     * @param u: the identifier of the first endpoint
     * @param v: the identifier of the second endpoint
     * @param weight: the edge's weight
     * @return none
     */
    private KEdge(int u, int v, int weight) {
      this.u = u;
      this.v = v;
      this.weight = weight;
    }
  }

  
  private static class VertexMap {
    private Entry[] buckets;
    private int size;

    /* Creates a map accomodating the specified number of entries.
     * @param expected: the expected number of vertex mappings
     * @return none
     */
    private VertexMap(int expected) {
      buckets = new Entry[nextPrime(Math.max(expected, 1))];
      size = 0;
    }

    /* Adds an entry or replaces the value of an existing mapping.
     * @param key: the vertex to add or update
     * @param value: the value to associate with key
     * @return none
     */
    private void put(Object key, int value) {
      int b = index(key, buckets.length);
      for (Entry e = buckets[b]; e != null; e = e.next) {
        if (e.key.equals(key)) {
          e.value = value;
          return;
        }
      }
      buckets[b] = new Entry(key, value, buckets[b]);
      size++;
      if (size > buckets.length) {
        resize(nextPrime(2 * buckets.length));
      }
    }

    /* Gets a value associated with a given key if it exists
     * @param key: the vertex object to find
     * @return the targeted identifier, or -1 if value doesn't exist
     */
    private int get(Object key) {
      for (Entry e = buckets[index(key, buckets.length)]; e != null;
           e = e.next) {
        if (e.key.equals(key)) {
          return e.value;
        }
      }
      return -1;
    }


    /* Rebuilds every mapping into a bucket array with the specified length.
     * @param newLength: the number of buckets in the new array
     * @return none
     */
    private void resize(int newLength) {
      Entry[] old = buckets;
      buckets = new Entry[newLength];
      
      for (int i = 0; i < old.length; i++) {
        Entry e = old[i];
        while (e != null) {
          Entry next = e.next;
          int b = index(e.key, newLength);
          e.next = buckets[b];
          buckets[b] = e;
          e = next;
        }
      }
    }


    /* Converts a key's hash code into a valid bucket index.
     * @param key: the key whose bucket is requested
     * @param length: the number of buckets
     * @return: the bucket index for key
     */
    private static int index(Object key, int length) {
      int h = key.hashCode() % length;
      return h < 0 ? h + length : h;
    }

    /* Gets the smallest prime number greater than or equal to a specified value
     * @param n: number representing lower bound of prime search
     * @return: the smallest prime number at least n
     */
    private static int nextPrime(int n) {
      if (n <= 2) {
        return 2;
      }
      int p = (n % 2 == 0) ? n + 1 : n;
      while (!isPrime(p)) {
        p += 2;
      }
      return p;
    }

    /* Tests whether a positive odd number is prime.
     * @param n: the number to test
     * @return true when n is prime; otherwise false
     */
    private static boolean isPrime(int n) {
      for (int d = 3; (long) d * d <= n; d += 2) {
        if (n % d == 0) {
          return false;
        }
      }
      return true;
    }

    private static class Entry {
      private final Object key;
      private int value;
      private Entry next;

      /* Creates an entry containing a specified key value pair
      * that is linked to the specified next entry.
      * @param key: the key for current entry
      * @param value: the value for current entry
      * @param next: the next item in the bucket chain of Entry type if it exists
      * @return none
      */
      private Entry(Object key, int value, Entry next) {
        this.key = key;
        this.value = value;
        this.next = next;
      }
    }
  }

}
