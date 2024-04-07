package com.alvaria.test.pqueue.util.tree.augmented;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import java.util.stream.StreamSupport;
import org.junit.jupiter.api.Test;

class TreeTest {

  @Test
  void vanillaItemRankTest() {
    Tree<Integer> tree = new Tree<>();
    tree.add(1);
    tree.add(3);
    tree.add(5);

    assertThat(tree.getItemWithRank(0)).isEqualTo(1);
    assertThat(tree.getItemWithRank(1)).isEqualTo(3);
    assertThat(tree.getItemWithRank(2)).isEqualTo(5);

  }

  @Test
  void vanillaRankByItemTest() {
    Tree<Integer> tree = new Tree<>();
    tree.add(1);
    tree.add(3);
    tree.add(5);

    assertThat(tree.getRankByItem(1)).isEqualTo(0);
    assertThat(tree.getRankByItem(3)).isEqualTo(1);
    assertThat(tree.getRankByItem(5)).isEqualTo(2);

  }

  @Test
  void rankByItemAnotherOrderTest() {
    Tree<Integer> tree = new Tree<>();
    tree.add(5);
    tree.add(1);
    tree.add(3);

    assertThat(tree.getRankByItem(1)).isEqualTo(0);
    assertThat(tree.getRankByItem(3)).isEqualTo(1);
    assertThat(tree.getRankByItem(5)).isEqualTo(2);

  }

  @Test
  void vanillaIterableTest() {
    Tree<Integer> tree = new Tree<>();

    tree.add(8);
    tree.add(5);
    tree.add(12);
    tree.add(14);
    tree.add(7);
    tree.add(13);
    tree.add(1);

    Integer[] iterationResult = StreamSupport.stream(tree.spliterator(), false)
        .toArray(Integer[]::new);
    assertThat(iterationResult).isEqualTo(new Integer[]{1, 5, 7, 8, 12, 13, 14});

  }
}