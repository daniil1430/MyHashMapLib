package ru.vsu.cs.oop.tolubaev_d_i.my_hash_map;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class MyHashMap<K, V> implements Iterable<K> {

    private List<List<K>> keys = new ArrayList<>();
    private List<List<V>> values = new ArrayList<>();
    private int size = 16;

    public MyHashMap() {
        for (int i = 0; i < size; i++) {
            keys.add(new ArrayList<>());
            values.add(new ArrayList<>());
        }
    }

    private int hash(K key) {
        return Math.abs(key.hashCode() % size);
    }

    public void put(K key, V value) {
        int idx = hash(key);
        List<K> bucketKeys = keys.get(idx);
        List<V> bucketValues = values.get(idx);

        int pos = bucketKeys.indexOf(key);
        if (pos >= 0) {
            bucketValues.set(pos, value);
        } else {
            bucketKeys.add(key);
            bucketValues.add(value);
        }
    }

    public V get(K key) {
        int idx = hash(key);
        List<K> bucketKeys = keys.get(idx);
        int pos = bucketKeys.indexOf(key);
        if (pos >= 0) {
            return values.get(idx).get(pos);
        }
        return null;
    }

    public boolean remove(K key) {
        int idx = hash(key);
        List<K> bucketKeys = keys.get(idx);
        List<V> bucketValues = values.get(idx);

        int pos = bucketKeys.indexOf(key);
        if (pos >= 0) {
            bucketKeys.remove(pos);
            bucketValues.remove(pos);
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder result = new StringBuilder();
        result.append("{\n");
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < keys.get(i).size(); j++) {
                result.append("  ")
                        .append(keys.get(i).get(j))
                        .append(" -> ")
                        .append(values.get(i).get(j))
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
                if (elementIndex < keys.get(bucketIndex).size()) {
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
            K key = keys.get(bucketIndex).get(elementIndex);
            elementIndex++;
            return key;
        }
    }
}