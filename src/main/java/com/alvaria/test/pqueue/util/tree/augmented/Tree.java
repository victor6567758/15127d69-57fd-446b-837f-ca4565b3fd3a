package com.alvaria.test.pqueue.util.tree.augmented;

import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.BiFunction;
import java.util.function.Function;
import lombok.Getter;

public class Tree<K extends Comparable<? super K>, T> implements Iterable<Entry<K, T>> {

  private final Entry<K, T> leaf;

  private final BiFunction<K, T, Entry<K, T> > nodeCreator;

  @Getter
  protected Entry<K, T> root;

  protected final Comparator<Entry<K, T>> comparator = new Comparator<Entry<K, T>>() {
    public int compare(Entry<K, T> entry1, Entry<K, T> entry2) {
      return entry1.getKey().compareTo(entry2.getKey());
    }
  };

  public Tree(BiFunction<K, T, Entry<K, T> > nodeCreator) {
    this.nodeCreator = nodeCreator;
    this.leaf = nodeCreator.apply(null, null);
    root = leaf;
  }

  public Tree() {
    this(Entry::new);
  }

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


  public Entry<K, T> add(K key, T value) {
    Entry<K, T> newEntry = nodeCreator.apply(key, value);
    root = root.insert(newEntry, false, comparator);
    return newEntry;
  }

  @Override
  public Iterator<Entry<K, T>> iterator() {
    return new Tree.TreeIterator();
  }

  public Entry<K, T> findNoException(K key) {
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

  public Entry<K, T> findByKey(K key) {
    return findNoException(key);
  }



  public Entry<K, T> insertIfEmpty(K key, Function<K, T> supplier) {
    Entry<K, T> entry = findNoException(key);
    if (entry == null) {
      T value = supplier.apply(key);
      return add(key, value);
    } else {
      throw new IllegalArgumentException("Key: " + key + " already exists");
    }
  }


  public boolean contains(K key) {
    return findNoException(key) != null;
  }

  public Entry<K, T> remove(K key) {
    Entry<K, T> entry = findNoException(key);
    if (entry != null) {
      root = entry.remove();
      return entry;
    } else {
      throw new NoSuchElementException("Element with key: " + key + " not found");
    }
  }

  public Entry<K, T> removeNoException(K key) {
    Entry<K, T> entry = findNoException(key);
    if (entry != null) {
      root = entry.remove();
      return entry;
    } else {
      return null;
    }
  }

  public Entry<K, T> removeMinElement() {
    Entry<K, T> minElement = min();
    if (minElement == null) {
      throw new IllegalArgumentException("Cannot find minimum element");
    }

    root = minElement.remove();
    return minElement;
  }

  public Entry<K, T> min() {
    Entry<K, T> minEntry= root.min();
    if (minEntry == null) {
      throw new IllegalArgumentException("Cannot find minimum element");
    }
    return minEntry;
  }

  public Entry<K, T> getItemWithRank(int rank) {
    return getNodeWithRankHelper(root, rank);
  }

  public int getRankByItem(K key) {
    Entry<K, T> itemNode = findNoException(key);

    return getRankByItemHelper(root, itemNode);
  }

  public int size() {
    return root.size;
  }

  protected Entry<K, T> getNodeWithRankHelper(Entry<K, T> entry, int rank) {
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

  protected int getRankByItemHelper(Entry<K, T> rootEntry, Entry<K, T> itemEntry) {
    if (itemEntry == null) {
      throw new NoSuchElementException("Element not found");
    }

    if (comparator.compare(itemEntry, rootEntry) == 0) {
      return itemEntry.left.getSize();
    }

    if (comparator.compare(itemEntry, rootEntry) < 0) {
      return getRankByItemHelper(rootEntry.left, itemEntry);
    } else {
      return 1 + rootEntry.left.getSize() + getRankByItemHelper(rootEntry.right, itemEntry);
    }

  }


}
