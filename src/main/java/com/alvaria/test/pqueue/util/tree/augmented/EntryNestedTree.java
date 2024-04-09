package com.alvaria.test.pqueue.util.tree.augmented;

import java.util.NoSuchElementException;

public class EntryNestedTree<K extends Comparable<? super K>, T> extends EntryTree<K, T> {

  public EntryNestedTree() {
    super(EntryNested::new);
  }

  public int getRankByItem2(K key) {
    EntryNested<K, T> itemNode = (EntryNested<K, T>) find(key);
    return getRankByItemHelper2((EntryNested<K, T>) root, itemNode);
  }

  public <K2>  int getFullRank(K key1, K key2) {
    EntryNested<K, T> itemNode = (EntryNested<K, T>) find(key1);
    int rank1 = getRankByItemHelper2((EntryNested<K, T>) root, itemNode);

    if (itemNode.getValue() instanceof EntryTree<?,?> internalTree) {
      int rank2 = internalTree.getRankByItem(key2);
    } else {
      throw new IllegalArgumentException("Invalid internal tree");
    }

  }

  private int getRankByItemHelper2(EntryNested<K, T> rootEntry, EntryNested<K, T> itemEntry) {
    if (itemEntry == null) {
      throw new NoSuchElementException("Element not found");
    }

    if (comparator.compare(itemEntry, rootEntry) == 0) {
      return ((EntryNested<K, T>) itemEntry.left).getFullContentSize();
    }

    if (comparator.compare(itemEntry, rootEntry) < 0) {
      return getRankByItemHelper2((EntryNested<K, T>) rootEntry.left, itemEntry);
    } else {
      return rootEntry.getThisContentSize() +
          ((EntryNested<K, T>) rootEntry.left).getFullContentSize() +
          getRankByItemHelper2((EntryNested<K, T>) rootEntry.right, itemEntry);
    }

  }
}
