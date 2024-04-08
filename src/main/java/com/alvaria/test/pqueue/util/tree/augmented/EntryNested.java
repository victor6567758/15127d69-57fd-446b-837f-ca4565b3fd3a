package com.alvaria.test.pqueue.util.tree.augmented;

import lombok.Getter;

@Getter
public class EntryNested<K, T> extends Entry<K, T> {

  private int fullContentSize;

  private int thisContentSize;

  public EntryNested(K key, T value) {
    super(key, value);
  }

  @Override
  @SuppressWarnings("unchecked")
  public boolean augment() {

    if (value instanceof EntryTree<?, ?> eValue) {
      fullContentSize = eValue.getRoot().getSize();
      thisContentSize = fullContentSize;
    }

    if (left.value instanceof EntryTree<?, ?> lValue) {
      fullContentSize += lValue.getRoot().getSize();
    }

    if (right.value instanceof EntryTree<?, ?> rValue) {
      fullContentSize += rValue.getRoot().getSize();
    }

    return super.augment();
  }
}
