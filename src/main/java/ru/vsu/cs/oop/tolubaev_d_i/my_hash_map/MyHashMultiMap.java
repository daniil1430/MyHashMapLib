package ru.vsu.cs.oop.tolubaev_d_i.my_hash_map;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class MyHashMultiMap<K, V> implements Iterable<K> {

    private static class Entry<K, V> {
        private K key;
        private List<V> values;

        public Entry(K key) {
            this.key = key;
            this.values = new ArrayList<>();
        }

        public K getKey() {
            return key;
        }

        public List<V> getValues() {
            return values;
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

    public MyHashMultiMap() {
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

        Entry<K, V> searchEntry = new Entry<>(key);
        int pos = bucket.indexOf(searchEntry);

        if (pos >= 0) {
            bucket.get(pos).getValues().add(value);
        } else {
            Entry<K, V> newEntry = new Entry<>(key);
            newEntry.getValues().add(value);
            bucket.add(newEntry);
        }
    }

    public List<V> get(K key) {
        int idx = hash(key);
        List<Entry<K, V>> bucket = buckets.get(idx);

        Entry<K, V> searchEntry = new Entry<>(key);
        int pos = bucket.indexOf(searchEntry);

        if (pos >= 0) {
            return bucket.get(pos).getValues();
        }
        return null;
    }

    public boolean removeKey(K key) {
        int idx = hash(key);
        List<Entry<K, V>> bucket = buckets.get(idx);

        Entry<K, V> searchEntry = new Entry<>(key);
        int pos = bucket.indexOf(searchEntry);

        if (pos >= 0) {
            bucket.remove(pos);
            return true;
        }
        return false;
    }

    public boolean removeValue(K key, V value) {
        int idx = hash(key);
        List<Entry<K, V>> bucket = buckets.get(idx);

        Entry<K, V> searchEntry = new Entry<>(key);
        int pos = bucket.indexOf(searchEntry);

        if (pos >= 0) {
            Entry<K, V> entry = bucket.get(pos);
            boolean removed = entry.getValues().remove(value);

            if (entry.getValues().isEmpty()) {
                bucket.remove(pos);
            }
            return removed;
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
                        .append(entry.getValues())
                        .append("\n");
            }
        }
        result.append("}");
        return result.toString();
    }

    @Override
    public Iterator<K> iterator() {
        return new MyHashMultiMapIterator();
    }

    private class MyHashMultiMapIterator implements Iterator<K> {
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