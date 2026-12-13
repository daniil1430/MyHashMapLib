package ru.vsu.cs.oop.tolubaev_d_i.my_hash_map;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class MyHashMap<K, V> implements Iterable<K> {

    private static class Entry<K, V> {
        private K key;
        private V value;

        public Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }

        public K getKey() {
            return key;
        }
        public V getValue() {
            return value;
        }

        public void setValue(V value) {
            this.value = value;
        }
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }
            Entry<?, ?> entry = (Entry<?, ?>) obj;
            return key != null ? key.equals(entry.key) : entry.key == null;
        }

        @Override
        public int hashCode() {
            return key != null ? key.hashCode() : 0;
        }
    }


    private List<List<Entry<K, V>>> buckets = new ArrayList<>();
    private int size = 16;

    public MyHashMap() {
        for (int i = 0; i < size; i++) {
            buckets.add(new ArrayList<>());
        }
    }

    private int hash(K key) {
        return Math.abs(key.hashCode() % size);
    }

    public void put(K key, V value) {
        int idx = hash(key);
        List<Entry<K, V>> bucket = buckets.get(idx);

        Entry<K, V> searchEntry = new Entry<>(key, null);
        int pos = bucket.indexOf(searchEntry);
        if (pos >= 0) {
            bucket.get(pos).setValue(value);
        } else {
            bucket.add(new Entry<>(key, value));
        }
    }

    public V get(K key) {
        int idx = hash(key);
        List<Entry<K, V>> bucket = buckets.get(idx);

        Entry<K, V> searchEntry = new Entry<>(key, null);
        int pos = bucket.indexOf(searchEntry);

        if (pos >= 0) {
            return bucket.get(pos).getValue();
        }
        return null;
    }

    public boolean remove(K key) {
        int idx = hash(key);
        List<Entry<K, V>> bucket = buckets.get(idx);

        Entry<K, V> searchEntry = new Entry<>(key, null);
        int pos = bucket.indexOf(searchEntry);

        if (pos >= 0) {
            bucket.remove(pos);
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();
        result.append("{\n");
        for (int i = 0; i < size; i++) {
            List<Entry<K, V>> bucket = buckets.get(i);
            for (int j = 0; j < bucket.size(); j++) {
                Entry<K, V> entry = bucket.get(j);
                result.append("  ")
                        .append(entry.getKey())
                        .append(" -> ")
                        .append(entry.getValue())
                        .append("\n");
            }
        }
        result.append("}");
        return result.toString();
    }

    @Override
    public Iterator<K> iterator() {
        return new MyHashMapIterator();
    }

    private class MyHashMapIterator implements Iterator<K> {
        private int bucketIndex = 0;
        private int elementIndex = 0;

        @Override
        public boolean hasNext() {
            while (bucketIndex < size) {
                if (elementIndex < buckets.get(bucketIndex).size()) {
                    return true;
                }
                bucketIndex++;
                elementIndex = 0;
            }
            return false;
        }

        @Override
        public K next() {
            if (!hasNext()) {
                throw new NoSuchElementException();
            }
            K key = buckets.get(bucketIndex).get(elementIndex).getKey();
            elementIndex++;
            return key;
        }
    }
}