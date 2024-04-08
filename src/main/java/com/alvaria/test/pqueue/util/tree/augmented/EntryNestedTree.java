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

  private int getRankByItemHelper2(EntryNested<K, T> entry, EntryNested<K, T> itemEntry) {
    if (itemEntry == null) {
      throw new NoSuchElementException("Element not found");
    }

    if (comparator.compare(itemEntry, entry) == 0) {
      return ((EntryNested<K, T>) itemEntry.left).getFullContentSize();
    }

    if (comparator.compare(itemEntry, entry) < 0) {
      return getRankByItemHelper2((EntryNested<K, T>) entry.left, itemEntry);
    } else {
      return entry.getThisContentSize() +
          ((EntryNested<K, T>) entry.left).getFullContentSize() +
          getRankByItemHelper2((EntryNested<K, T>) entry.right, itemEntry);
    }

  }
}
