package com.alvaria.test.pqueue.util.tree.augmented;

import com.alvaria.test.pqueue.util.tree.red_black_node.RedBlackNode;

public class Node<T> extends RedBlackNode<Node<T>> {
  /** The value we are storing in the node. */
  public final T value;

  /** The number of nodes in this subtree. */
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
}
