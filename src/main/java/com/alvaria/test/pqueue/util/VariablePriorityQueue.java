package com.alvaria.test.pqueue.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

public class VariablePriorityQueue<T> {

  private class Node {

    T item;
    int priority;

    Node(T item, int priority) {
      this.item = item;
      this.priority = priority;
    }
  }

  private List<Node> heap;
  private Map<T, Integer> itemIndices; // Maps items to their indices in the heap

  VariablePriorityQueue() {
    heap = new ArrayList<>();
    itemIndices = new HashMap<>();
  }

  public void insert(T item, int priority) {
    heap.add(new Node(item, priority));
    itemIndices.put(item, heap.size() - 1);
    bubbleUp(heap.size() - 1);
  }

  public void updatePriority(T item, int newPriority) {
    Integer index = itemIndices.get(item);
    if (index == null) {
      throw new IllegalArgumentException("Item not found in the queue");
    }

    Node node = heap.get(index);
    int oldPriority = node.priority;
    node.priority = newPriority;

    if (newPriority > oldPriority) {
      bubbleDown(index);
    } else if (newPriority < oldPriority) {
      bubbleUp(index);
    }
  }

  public T extractMax() {
    if (isEmpty()) {
      throw new NoSuchElementException("Queue is empty");
    }
    T maxItem = heap.get(0).item;
    itemIndices.remove(maxItem);
    heap.set(0, heap.get(heap.size() - 1));
    heap.remove(heap.size() - 1);
    if (!isEmpty()) {
      bubbleDown(0);
    }
    return maxItem;
  }

  public boolean isEmpty() {
    return heap.isEmpty();
  }

  private void bubbleUp(int i) {
    while (i > 0 && heap.get(parent(i)).priority < heap.get(i).priority) {
      swap(i, parent(i));
      i = parent(i);
    }
  }

  private void bubbleDown(int i) {
    int maxIndex = i;
    int left = leftChild(i);
    if (left < heap.size() && heap.get(left).priority > heap.get(maxIndex).priority) {
      maxIndex = left;
    }
    int right = rightChild(i);
    if (right < heap.size() && heap.get(right).priority > heap.get(maxIndex).priority) {
      maxIndex = right;
    }
    if (i != maxIndex) {
      swap(i, maxIndex);
      bubbleDown(maxIndex);
    }
  }

  private int parent(int i) {
    return (i - 1) / 2;
  }

  private int leftChild(int i) {
    return 2 * i + 1;
  }

  private int rightChild(int i) {
    return 2 * i + 2;
  }

  private void swap(int i, int j) {
    Node temp = heap.get(i);
    heap.set(i, heap.get(j));
    heap.set(j, temp);
    itemIndices.put(heap.get(i).item, i);
    itemIndices.put(heap.get(j).item, j);
  }
}
