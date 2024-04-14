package com.alvaria.test.pqueue.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

import com.alvaria.test.pqueue.util.tree.augmented.Entry;
import com.alvaria.test.pqueue.util.tree.augmented.NestedTree;
import com.alvaria.test.pqueue.util.tree.augmented.Tree;
import java.util.List;
import java.util.Spliterator;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.Test;

class UtilTest {

  @Test
  void mergeTestVanilla() {
    NestedTree<Integer, Integer, Tree<Integer, String>> tree = new NestedTree<>();

    Tree<Integer, String> subtree1 = new Tree<>();
    subtree1.add(1, "foo11");
    subtree1.add(3, "m2");

    Tree<Integer, String> subtree2 = new Tree<>();
    subtree2.add(6, "foo33");
    subtree2.add(0, "foo21");

    tree.add(0, subtree1);
    tree.add(5, subtree2);

    Tree<Integer, String> result = Util.mergeTwoEntries(tree, 0, 5);
    List<Integer> resultKeys = StreamSupport.stream(result.spliterator(), false)
        .map(Entry::getKey)
        .toList();

    assertThat(resultKeys).containsExactly(0, 1, 3, 6);
  }
}