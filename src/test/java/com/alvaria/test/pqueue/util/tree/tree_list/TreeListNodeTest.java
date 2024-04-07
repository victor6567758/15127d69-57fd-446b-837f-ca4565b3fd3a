package com.alvaria.test.pqueue.util.tree.tree_list;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class TreeListNodeTest {

  @Test
  void vanillaTest() {
    List<Integer> treeList = new TreeList<>();
    treeList.addAll(Arrays.asList(3, 1, 0));
    // 0, 1, 3
    assertThat(treeList.get(0)).isEqualTo(0);
    assertThat(treeList.get(1)).isEqualTo(1);
    assertThat(treeList.get(2)).isEqualTo(3);

  }

}