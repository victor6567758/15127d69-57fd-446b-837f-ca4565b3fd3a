package com.alvaria.test.pqueue.util.tree.augmented;

import lombok.Getter;

@Getter
public class EntryNested<K extends Comparable<? super K>, T> extends Entry<K, T> {

  private int fullContentSize;

  private int thisContentSize;

  public EntryNested(K key, T value) {
    super(key, value);
  }

  @Override
  public boolean augment() {

    if (value != null) {
      fullContentSize = ((Tree<?, ?>)value).getRoot().getSize();
      thisContentSize = fullContentSize;
    }

    if (left.value != null) {
      fullContentSize += ((Tree<?, ?>)left.value).getRoot().getSize();
    }

    if (right.value != null) {
      fullContentSize += ((Tree<?, ?>)right.value).getRoot().getSize();
    }

    return super.augment();
  }


}
