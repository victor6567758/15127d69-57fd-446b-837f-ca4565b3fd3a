package com.alvaria.test.pqueue.util.tree.augmented;

import com.alvaria.test.pqueue.util.tree.red_black_node.RedBlackNode;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@RequiredArgsConstructor
@Getter
@EqualsAndHashCode(of={"key"})
@ToString
public class Entry<K, T> extends RedBlackNode<Entry<K, T>> {
  private final K key;

  private final T value;

  private int size;

  private int contentSize;


  @Override
  @SuppressWarnings("unchecked")
  public boolean augment() {

    if (value instanceof EntryTree eValue) {
      contentSize = eValue.getRoot().getSize();
    }

    if (left.value instanceof EntryTree lValue) {
      contentSize += lValue.getRoot().getSize();
    }

    if (right.value instanceof EntryTree rValue) {
      contentSize += rValue.getRoot().getSize();
    }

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
