package com.alvaria.test.pqueue.util.tree.augmented;

import lombok.Getter;

@Getter
public class EntryNested<K, T> extends Entry<K, T> {

  private int contentSize;

  public EntryNested(K key, T value) {
    super(key, value);
  }

  @Override
  @SuppressWarnings("unchecked")
  public boolean augment() {

    if (value instanceof EntryTree<?, ?> eValue) {
      contentSize = eValue.getRoot().getSize();
    }

    if (left.value instanceof EntryTree<?, ?> lValue) {
      contentSize += lValue.getRoot().getSize();
    }

    if (right.value instanceof EntryTree<?, ?> rValue) {
      contentSize += rValue.getRoot().getSize();
    }

    return super.augment();
  }
}
