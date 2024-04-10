package com.alvaria.test.pqueue.util.tree.augmented;

import java.util.NoSuchElementException;

public class NestedTree<K extends Comparable<? super K>, T extends Tree<K, ?>> extends Tree<K, T> {

  public NestedTree() {
    super(EntryNested::new);
  }


  public int getRankByItem2(K key) {
    EntryNested<K, T> itemNode = (EntryNested<K, T>) find(key);
    return getRankByItemHelper2((EntryNested<K, T>) root, itemNode);
  }

  public int getFullRank(K upperKey, K innerKey) {
    EntryNested<K, T> upperNode = (EntryNested<K, T>) find(upperKey);
    int rank1 = getRankByItemHelper2((EntryNested<K, T>)root, upperNode);

    int rank2 = upperNode.getValue().getRankByItem(innerKey);
    return rank1 + rank2;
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
