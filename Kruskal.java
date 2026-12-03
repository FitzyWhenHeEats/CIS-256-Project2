package graphalg;

import graph.*;
import set.*;

public class Kruskal {

  /**
   * Running time:  O(|V| + |E| log |E|).
   *
   * @param g The weighted, undirected graph whose MST we want to compute
   * @return A newly constructed WUGraph representing the MST of g
   */

  public static WUGraph minSpanTree(WUGraph g) {
    WUGraph t = new WUGraph();
    Object[] vertices = g.getVertices();
    int numVertices = vertices.length;

    // Copy every vertex into T and give each one a unique integer
    VertexMap ids = new VertexMap(numVertices);
    for (int i = 0; i < numVertices; i++) {
      t.addVertex(vertices[i]);
      ids.put(vertices[i], i);
    }

    // Collect every edge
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

    // Sort the edges by weight in O(|E| log |E|).
    mergeSort(edges, numEdges);

    // Scan edges in order, add an edge to T whenever its endpoints are in different sets then merge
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

  //mergeSort() sorts the first n entries of an array of edges by weight in ascending order. 
  private static void mergeSort(KEdge[] a, int n) {
    if (n < 2) {
      return;
    }
    KEdge[] temp = new KEdge[n];
    mergeSort(a, temp, 0, n - 1);
  }

  //mergeSort() recursively sorts a[lo..hi] by weight
  private static void mergeSort(KEdge[] a, KEdge[] temp, int lo, int hi) {
    if (lo >= hi) {
      return;
    }
    int mid = lo + (hi - lo) / 2;
    mergeSort(a, temp, lo, mid);
    mergeSort(a, temp, mid + 1, hi);
    merge(a, temp, lo, mid, hi);
  }

  //merge() merges the sorted ranges into one sorted range
  private static void merge(KEdge[] a, KEdge[] temp, int lo, int mid,
                            int hi) {
    for (int k = lo; k <= hi; k++) {
      temp[k] = a[k];
    }
    int i = lo;
    int j = mid + 1;
    for (int k = lo; k <= hi; k++) {
      if (i > mid) {
        a[k] = temp[j++];
      } else if (j > hi) {
        a[k] = temp[i++];
      } else if (temp[j].weight < temp[i].weight) {
        a[k] = temp[j++];
      } else {
        a[k] = temp[i++];      
      }
    }
  }


  private static class KEdge {
    private int u;
    private int v;
    private int weight;

    //Constructs an edge between vertex ids u and v with the given weight.
     
    private KEdge(int u, int v, int weight) {
      this.u = u;
      this.v = v;
      this.weight = weight;
    }
  }

  
  //VertexMap uses the objects' hashCode() and equals(), so two equal objects are the same key
  private static class VertexMap {
    private Entry[] buckets;
    private int size;

    private VertexMap(int expected) {
      buckets = new Entry[nextPrime(Math.max(expected, 1))];
      size = 0;
    }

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

    //get() returns the id mapped to key, or -1 if key is absent.
    private int get(Object key) {
      for (Entry e = buckets[index(key, buckets.length)]; e != null;
           e = e.next) {
        if (e.key.equals(key)) {
          return e.value;
        }
      }
      return -1;
    }


    //resize() rehashes every entry into a new bucket array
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


    //index() compresses key's hash code into a bucket index
    private static int index(Object key, int length) {
      int h = key.hashCode() % length;
      return h < 0 ? h + length : h;
    }

    //nextPrime() returns the smallest prime that is at least n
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

    //isPrime() returns true if odd number n is prime
    private static boolean isPrime(int n) {
      for (int d = 3; (long) d * d <= n; d += 2) {
        if (n % d == 0) {
          return false;
        }
      }
      return true;
    }

    private static class Entry {
      private Object key;
      private int value;
      private Entry next;

      private Entry(Object key, int value, Entry next) {
        this.key = key;
        this.value = value;
        this.next = next;
      }
    }
  }

}
