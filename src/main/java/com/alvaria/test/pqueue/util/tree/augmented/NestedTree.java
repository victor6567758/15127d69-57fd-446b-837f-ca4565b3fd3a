package com.alvaria.test.pqueue.util.tree.augmented;

import com.alvaria.test.pqueue.model.QueueData;
import java.util.NoSuchElementException;

public class NestedTree<KE extends Comparable<? super KE>,
    KI extends Comparable<? super KI>, T extends Tree<KI, ?>> extends Tree<KE, T> {

  public NestedTree() {
    super(EntryNested::new);
  }


  public int getRankByItem2(KE key) {
    EntryNested<KE, T> itemNode = (EntryNested<KE, T>) findNoException(key);
    return getRankByItemHelper2((EntryNested<KE, T>) root, itemNode);
  }

  public int getFullRank(KE upperKey, KI innerKey) {
    EntryNested<KE, T> upperNode = (EntryNested<KE, T>) findNoException(upperKey);
    int rank1 = getRankByItemHelper2((EntryNested<KE, T>)root, upperNode);

    int rank2 = upperNode.getValue().getRankByItem(innerKey);
    return rank1 + rank2;
  }

  private int getRankByItemHelper2(EntryNested<KE, T> rootEntry, EntryNested<KE, T> itemEntry) {
    if (itemEntry == null) {
      throw new NoSuchElementException("Element not found");
    }

    if (comparator.compare(itemEntry, rootEntry) == 0) {
      return ((EntryNested<KE, T>) itemEntry.left).getFullContentSize();
    }

    if (comparator.compare(itemEntry, rootEntry) < 0) {
      return getRankByItemHelper2((EntryNested<KE, T>) rootEntry.left, itemEntry);
    } else {
      return rootEntry.getThisContentSize() +
          ((EntryNested<KE, T>) rootEntry.left).getFullContentSize() +
          getRankByItemHelper2((EntryNested<KE, T>) rootEntry.right, itemEntry);
    }

  }

  public void flipSubtrees(KE key1, KE key2) {
    Entry<KE, T> entry1 = removeNoException(key1);
    Entry<KE, T> entry2 = removeNoException(key2);

    if (entry1 != null) {
      add(key2, entry1.getValue());
    }

    if (entry2 != null) {
      add(key1, entry2.getValue());
    }



  }
}
