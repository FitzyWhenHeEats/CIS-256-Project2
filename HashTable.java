
package dict;

import java.util.Objects;

public class HashTable<K, V> {
    private static final int MIN_CAPACITY = 16;
    private static final double MAX_LOAD = 0.75;
    private static final double MIN_LOAD = 0.25;

    private static class Entry<K, V> {
        private final K key;
        private V value;
        private Entry<K, V> next;

         /* Creates a table entry containing a specified key value pair
         * that is linked to the specified next entry.
         * @param key: the key for current entry
         * @param value: the value for current entry
         * @param next: the next item in the bucket chain of Entry type if it exists
         * @return none
         */
        private Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<K, V>[] buckets;
    private int size;

    /* Creates an empty hash table with predetermrined 
    *  number of distinct buckets that elements belong to
    *  @param none
    *  @return none
    */
    public HashTable() {
        buckets = newBuckets(MIN_CAPACITY);
    }

    /* Creates an empty bucket array with the specified capacity.
     * @param capacity: the number of buckets to create
     * @return new empty bucket array
     */
    @SuppressWarnings("unchecked")
    private Entry<K, V>[] newBuckets(int capacity) {
        return (Entry<K, V>[]) new Entry<?, ?>[capacity];
    }

    /* Converts a key's hash code to a valid bucket index.
     * @param key: the key cooresponding to target bucket
     * @param capacity: the number of buckets available
     * @return bucket index for the key
     */
    private int index(K key, int capacity) {
        int hash = Objects.hashCode(key);
        hash ^= hash >>> 16;
        return Math.floorMod(hash, capacity);
    }

    /* Gets the number of key-value entries in a hashtable.
     * @param none
     * @return number of entries in a table
     */
    public int size() {
        return size;
    }

    /* Get a value associated with a given key if it exists
     * @param key: the key to search for
     * @return the associated value, or null
     */
    public V get(K key) {
        int bucket = index(key, buckets.length);
        Entry<K, V> entry = buckets[bucket];

        while (entry != null) {
            if (Objects.equals(entry.key, key)) {
                return entry.value;
            }
            entry = entry.next;
        }
        return null;
    }

    /* Adds an entry or replaces the value of an existing mapping.
     * @param key: the key to add or update; null is allowed
     * @param value: the value to associate with key
     */
    public void put(K key, V value) {
        int bucket = index(key, buckets.length);
        Entry<K, V> entry = buckets[bucket];

        while (entry != null) {
            if (Objects.equals(entry.key, key)) {
                entry.value = value;
                return;
            }
            entry = entry.next;
        }

        if (size + 1 > buckets.length * MAX_LOAD) {
            resize(buckets.length * 2);
            bucket = index(key, buckets.length);
        }

        buckets[bucket] = new Entry<>(key, value, buckets[bucket]);
        size++;
    }

    /* Removes a key and returns its cooresponding value if it exists
     * @param key: the key to remove
     * @return the removed value, or null
     */
    public V remove(K key) {
        int bucket = index(key, buckets.length);
        Entry<K, V> entry = buckets[bucket];
        Entry<K, V> previous = null;

        while (entry != null) {
            if (Objects.equals(entry.key, key)) {
                if (previous == null) {
                    buckets[bucket] = entry.next;
                } else {
                    previous.next = entry.next;
                }
                size--;

                if (buckets.length > MIN_CAPACITY &&
                        size < buckets.length * MIN_LOAD) {
                    resize(buckets.length / 2);
                }
                return entry.value;
            }
            previous = entry;
            entry = entry.next;
        }
        return null;
    }

    /* Rebuilds the hash table using the specified capacity as its size
     * @param capacity: the number of buckets in the rebuilt table
     * @return none
     */
    private void resize(int capacity) {
        Entry<K, V>[] oldBuckets = buckets;
        buckets = newBuckets(capacity);

        for (Entry<K, V> head : oldBuckets) {
            Entry<K, V> entry = head;
            while (entry != null) {
                Entry<K, V> next = entry.next;
                int bucket = index(entry.key, capacity);
                entry.next = buckets[bucket];
                buckets[bucket] = entry;
                entry = next;
            }
        }
    }
}
