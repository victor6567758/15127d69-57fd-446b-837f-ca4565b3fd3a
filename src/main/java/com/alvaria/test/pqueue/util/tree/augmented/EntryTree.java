package com.alvaria.test.pqueue.util.tree.augmented;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import lombok.Getter;

public class EntryTree<K extends Comparable<? super K>, T> implements Iterable<Entry<K, T>> {
  private final Entry<K, T> leaf = new Entry<K, T>(null, null);

  private final Comparator<Entry<K, T>> comparator = new Comparator<Entry<K, T>>() {
    public int compare(Entry<K, T> entry1, Entry<K, T> entry2) {
      return entry1.getKey().compareTo(entry2.getKey());
    }
  };

  private class TreeIterator implements Iterator<Entry<K, T>> {

    private Entry<K, T> entry;

    private Entry<K, T> nextEntry;

    private boolean haveCalledNext;

    private TreeIterator() {
      if (root.isLeaf()) {
        nextEntry = null;
      } else {
        nextEntry = root.min();
      }
    }

    @Override
    public boolean hasNext() {
      return nextEntry != null;
    }

    @Override
    public Entry<K, T> next() {
      if (nextEntry == null) {
        throw new NoSuchElementException("Reached the end of the list");
      }
      haveCalledNext = true;
      entry = nextEntry;
      nextEntry = nextEntry.successor();
      return entry;
    }

    @Override
    public void remove() {
      if (entry == null) {
        if (!haveCalledNext) {
          throw new IllegalStateException("Must call next() before calling remove()");
        } else {
          throw new IllegalStateException("Already removed this element");
        }
      }

      root = entry.remove();
      entry = null;
    }
  }

  @Getter
  private Entry<K, T> root = leaf;

  public void add(K key, T value) {
    root = root.insert(new Entry<K, T>(key, value), false, comparator);
  }

  @Override
  public Iterator<Entry<K, T>> iterator() {
    return new EntryTree.TreeIterator();
  }

  public Entry<K, T> find(K key) {
    Entry<K, T> node = root;
    while (!node.isLeaf()) {
      int c = key.compareTo(node.getKey());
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

  public boolean contains(K key) {
    return find(key) != null;
  }

  public void remove(K key) {
    Entry<K, T> node = find(key);
    if (node != null) {
      root = node.remove();
    } else {
      throw new NoSuchElementException("Element with key: " + key + " not found");
    }
  }

  public Entry<K, T> getItemWithRank(int rank) {
    return getNodeWithRankHelper(root, rank);
  }

  public int getRankByItem(K key) {
    Entry<K, T> itemNode = find(key);

    return getRankByItemHelper(root, itemNode);
  }

  public int getRankByItem2(K key) {
    Entry<K, T> itemNode = find(key);

    return getRankByItemHelper2(root, itemNode);
  }


  private Entry<K, T> getNodeWithRankHelper(Entry<K, T> entry, int rank) {
    if (rank < 0 || rank >= entry.getSize()) {
      throw new IndexOutOfBoundsException();
    }
    if (rank == entry.left.getSize()) {
      return entry;
    } else if (rank < entry.left.getSize()) {
      return getNodeWithRankHelper(entry.left, rank);
    } else {
      return getNodeWithRankHelper(entry.right, rank - entry.left.getSize() - 1);
    }
  }

  private int getRankByItemHelper(Entry<K, T> entry, Entry<K, T> itemEntry) {
    if (itemEntry == null) {
      throw new NoSuchElementException("Element not found");
    }

    if (comparator.compare(itemEntry, entry) == 0) {
      return itemEntry.left.getSize();
    }

    if (comparator.compare(itemEntry, entry) < 0) {
      return getRankByItemHelper(entry.left, itemEntry);
    } else {
      return 1 + entry.left.getSize() + getRankByItemHelper(entry.right, itemEntry);
    }

  }

  private int getRankByItemHelper2(Entry<K, T> entry, Entry<K, T> itemEntry) {
    if (itemEntry == null) {
      throw new NoSuchElementException("Element not found");
    }

    if (comparator.compare(itemEntry, entry) == 0) {
      return itemEntry.left.getContentSize();
    }

    if (comparator.compare(itemEntry, entry) < 0) {
      return getRankByItemHelper2(entry.left, itemEntry);
    } else {
      return entry.getContentSize() - 1 + entry.left.getContentSize() + getRankByItemHelper2(entry.right, itemEntry);
    }

  }
}
