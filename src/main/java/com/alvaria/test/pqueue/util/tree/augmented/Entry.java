package com.alvaria.test.pqueue.util.tree.augmented;

import com.alvaria.test.pqueue.util.tree.rbtree.RedBlackNode;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@RequiredArgsConstructor
@Getter
@EqualsAndHashCode(of={"key"})
@ToString
public class Entry<K extends Comparable<? super K>, T> extends RedBlackNode<Entry<K, T>> {
  protected final K key;

  protected final T value;

  protected int size;

  @Override
  public boolean augment() {

    int newSize = left.size + right.size + 1;
    if (newSize == size) {
      return false;
    } else {
      size = newSize;
      return true;
    }

  }

  @Override
  public void assertNodeIsValid() {
    int expectedSize;
    if (isLeaf()) {
      expectedSize = 0;
    } else {
      expectedSize = left.size + right.size + 1;
    }
    if (size != expectedSize) {
      throw new IllegalArgumentException("The node's size does not match that of the children");
    }
  }
}
