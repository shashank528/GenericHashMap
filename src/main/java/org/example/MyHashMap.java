package org.example;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

class Node<K,V>
{
    K key;
    V value;
    int hashCode;
    Node<K,V> next;
    public Node(K key, V value, int hashCode)
    {
        this.key = key;
        this.value = value;
        this.hashCode = hashCode;
        this.next = null;
    }
}
public class MyHashMap<K, V> {

    private int capacity;
    private final double loadFactor;
    private int size;
    private LinkedList<Node<K,V>>[] buckets;

    public MyHashMap() {
        this.capacity = 16;
        this.loadFactor = 0.75;
        this.size = 0;
        initBuckets();
    }

    private void initBuckets() {
        buckets = new LinkedList[capacity];
        for (int i = 0; i < capacity; i++)
            buckets[i] = new LinkedList<>();
    }

    private int hash(K key) {
        if (key == null) return 0;
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }

    public void put(K key, V value) {
        int hashCode = hash(key);
        int index = hashCode & (capacity - 1);
        Node<K,V> node = searchInBucket(index, key, hashCode);
        if (node == null) {
            buckets[index].add(new Node<>(key, value, hashCode));
            size++;
        } else {
            node.value = value;
        }
        if (size >= capacity * loadFactor) rehash();
    }

    public V get(K key) {
        int hashCode = hash(key);
        int index = hashCode & (capacity - 1);
        Node<K,V> node = searchInBucket(index, key, hashCode);
        return node == null ? null : node.value;
    }

    public boolean remove(K key) {
        int hashCode = hash(key);
        int index = hashCode & (capacity - 1);
        LinkedList<Node<K,V>> bucket = buckets[index];
        for (Node<K,V> node : bucket) {
            if (node.hashCode == hashCode && node.key.equals(key)) {
                bucket.remove(node);
                size--;
                return true;
            }
        }
        return false;
    }

    private Node<K,V> searchInBucket(int index, K key, int hashCode) {
        for (Node<K,V> node : buckets[index])
            if (node.hashCode == hashCode && node.key.equals(key))
                return node;
        return null;
    }

    private void rehash() {
        LinkedList<Node<K,V>>[] oldBuckets = buckets;
        capacity *= 2;
        size = 0;
        initBuckets();
        for (LinkedList<Node<K,V>> bucket : oldBuckets)
            for (Node<K,V> node : bucket)
                insertDirect(node.key, node.value, node.hashCode);
    }

    private void insertDirect(K key, V value, int hashCode) {
        int index = hashCode & (capacity - 1);
        buckets[index].add(new Node<>(key, value, hashCode));
        size++;
    }
    private List<K> keySet() {
        List<K> keys = new ArrayList<>();
        for (LinkedList<Node<K,V>> bucket : buckets)
            for (Node<K,V> node : bucket)
                keys.add(node.key);
        return keys;
    }
}
