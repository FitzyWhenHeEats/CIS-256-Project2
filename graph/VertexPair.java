
package graph;

import java.util.Objects;

public final class VertexPair {
    private final Object u;
    private final Object v;

    /* Creates an unordered pair containing two vertices.
     * @param u: first vertex in the pair
     * @param v: second vertex in the pair
     * @return none
     */
    public VertexPair(Object u, Object v) {
        this.u = u;
        this.v = v;
    }

    /* Compares this pair with another object regardless of vertex order
     * @param obj: the object to compare with this pair
     * @return true if obj is a VertexPair containing equal vertices in either
     * order, otherwise false
     */
    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof VertexPair)) {
            return false;
        }
        VertexPair pair = (VertexPair) obj;

        return (Objects.equals(u, pair.u) &&
                Objects.equals(v, pair.v)) ||
               (Objects.equals(u, pair.v) &&
                Objects.equals(v, pair.u));
    }

    /* Computes a hash code that is the same for both orders of this pair.
     * @param none
     * @return hash code for the two vertices
     */
    @Override
    public int hashCode() {
        int a = mix(Objects.hashCode(u));
        int b = mix(Objects.hashCode(v));

        return Integer.rotateLeft(Math.min(a, b), 16) ^ Math.max(a, b);
    }

    private static final int HASH_MULTIPLIER = 0x9e3779b9;

    /* Mixes the bits of a hash code
     * @param hash: the hash code to mix
     * @return: mixed hash code
     */
    private static int mix(int hash) {
        hash *= HASH_MULTIPLIER;
        return hash ^ (hash >>> 16);
    }
}
