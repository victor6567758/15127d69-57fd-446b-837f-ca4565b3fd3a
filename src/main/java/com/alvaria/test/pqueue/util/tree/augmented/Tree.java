package com.alvaria.test.pqueue.util.tree.augmented;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class Tree<T extends Comparable<? super T>> implements Iterable<T> {

  /**
   * The dummy leaf node.
   */
  private final Node<T> leaf = new Node<T>(null);

  private final Comparator<Node<T>> comparator = new Comparator<Node<T>>() {
    public int compare(Node<T> node1, Node<T> node2) {
      return node1.value.compareTo(node2.value);
    }
  };

  private class TreeIterator implements Iterator<T> {

    private Node<T> node;

    private Node<T> nextNode;

    private boolean haveCalledNext;

    private TreeIterator() {
      if (root.isLeaf()) {
        nextNode = null;
      } else {
        nextNode = root.min();
      }
    }

    @Override
    public boolean hasNext() {
      return nextNode != null;
    }

    @Override
    public T next() {
      if (nextNode == null) {
        throw new NoSuchElementException("Reached the end of the list");
      }
      haveCalledNext = true;
      node = nextNode;
      nextNode = nextNode.successor();
      return node.value;
    }

    @Override
    public void remove() {
      if (node == null) {
        if (!haveCalledNext) {
          throw new IllegalStateException("Must call next() before calling remove()");
        } else {
          throw new IllegalStateException("Already removed this element");
        }
      }

      root = node.remove();
      node = null;
    }
  }

  private Node<T> root = leaf;

  public void add(T value) {
    Node<T> newNode = new Node<T>(value);
    root = root.insert(newNode, false, comparator);
  }

  @Override
  public Iterator<T> iterator() {
    return new TreeIterator();
  }

  private Node<T> find(T value) {
    Node<T> node = root;
    while (!node.isLeaf()) {
      int c = value.compareTo(node.value);
      if (c == 0) {
        return node;
      } else if (c < 0) {
        node = node.left;
      } else {
        node = node.right;
      }
    }
    return null;
  }

  public boolean contains(T value) {
    return find(value) != null;
  }

  public void remove(T value) {
    Node<T> node = find(value);
    if (node != null) {
      root = node.remove();
    }
  }

  public T getItemWithRank(int rank) {
    return getNodeWithRankHelper(root, rank).value;
  }

  public int getRankByItem(T item) {
    Node<T> itemNode = find(item);

    return getRankByItemHelper(root, itemNode);
  }


  private Node<T> getNodeWithRankHelper(Node<T> node, int rank) {
    if (rank < 0 || rank >= node.size) {
      throw new IndexOutOfBoundsException();
    }
    if (rank == node.left.size) {
      return node;
    } else if (rank < node.left.size) {
      return getNodeWithRankHelper(node.left, rank);
    } else {
      return getNodeWithRankHelper(node.right, rank - node.left.size - 1);
    }
  }

  private int getRankByItemHelper(Node<T> node, Node<T> itemNode) {
    if (itemNode == null) {
      throw new IllegalArgumentException("Invalid item");
    }

    if (comparator.compare(itemNode, node) == 0) {
      return itemNode.left.size;
    }

    if (comparator.compare(itemNode, node) < 0) {
      return getRankByItemHelper(node.left, itemNode);
    } else {
      return 1 + node.left.size + getRankByItemHelper(node.right, itemNode);
    }

  }
}
