package com.alvaria.test.pqueue.util.tree.augmented;

import com.alvaria.test.pqueue.util.tree.red_black_node.RedBlackNode;

public class Node<T> extends RedBlackNode<Node<T>> {

  public final T value;

  public int size;

    public Node(T value) {
    this.value = value;
  }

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
