package com.alvaria.test.pqueue.util.tree.augmented;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import java.util.stream.StreamSupport;
import org.junit.jupiter.api.Test;

class TreeTest {

  @Test
  void vanillaItemRankTest() {
    Tree<Integer, String> tree = new Tree<>();
    tree.add(1, "foo1");
    tree.add(3, "foo2");
    tree.add(5, "foo3");

    assertThat(tree.getItemWithRank(0).getKey()).isEqualTo(1);
    assertThat(tree.getItemWithRank(1).getKey()).isEqualTo(3);
    assertThat(tree.getItemWithRank(2).getKey()).isEqualTo(5);

  }

  @Test
  void vanillaRankByItemTest() {
    Tree<Integer, String> tree = new Tree<>();
    tree.add(8, "foo3");
    tree.add(1, "foo1");
    tree.add(3, "foo2");
    tree.add(5, "foo3");

    assertThat(tree.getRankByItem(1)).isEqualTo(0);
    assertThat(tree.getRankByItem(3)).isEqualTo(1);
    assertThat(tree.getRankByItem(5)).isEqualTo(2);
    assertThat(tree.getRankByItem(8)).isEqualTo(3);

  }

  @Test
  void rankByItemAnotherOrderTest() {
    Tree<Integer, String> tree = new Tree<>();
    tree.add(5, "foo1");
    tree.add(1, "foo2");
    tree.add(3, "foo1");

    assertThat(tree.getRankByItem(1)).isEqualTo(0);
    assertThat(tree.getRankByItem(3)).isEqualTo(1);
    assertThat(tree.getRankByItem(5)).isEqualTo(2);

  }

  @Test
  void rankRemoveItemsTest() {
    Tree<Integer, String> tree = new Tree<>();

    tree.add(0, "f0");
    tree.add(5, "f5");
    tree.add(7, "f7");
    tree.remove(5);
    tree.add(9, "f9");

    // 0, 7, 9
    assertThat(tree.getRankByItem(0)).isEqualTo(0);
    assertThat(tree.getRankByItem(7)).isEqualTo(1);
    assertThat(tree.getRankByItem(9)).isEqualTo(2);
  }

  @Test
  void vanillaIterableTest() {
    Tree<Integer, String> tree = new Tree<>();

    tree.add(8, "foo8");
    tree.add(5, "foo5");
    tree.add(12, "foo12");
    tree.add(14, "foo14");
    tree.add(7, "foo7");
    tree.add(13, "foo13");
    tree.add(1, "foo1");

    Entry[] iterationResult = StreamSupport.stream(tree.spliterator(), false)
        .toArray(Entry[]::new);
    assertThat(iterationResult).isEqualTo(new Entry[]{
        new Entry<>(1, "foo1"), new Entry<>(5, "foo5"), new Entry<>(7, "foo7"),
        new Entry<>(8, "foo8"), new Entry<>(12, "foo12"),
        new Entry<>(13, "foo13"), new Entry<>(14, "foo14")});
  }

  @Test
  public void addDuplicateValuesTest() {
    Tree<Integer, String> tree = new Tree<>();

    tree.add(1, "foo8");
    tree.add(2, "foo5");
    tree.add(3, "foo_31");
    tree.add(3, "foo_32");
    tree.add(7, "foo7");

    Entry[] iterationResult = StreamSupport.stream(tree.spliterator(), false)
        .toArray(Entry[]::new);

    assertThat(iterationResult).isEqualTo(new Entry[]{
        new Entry<>(1, "foo8"), new Entry<>(2, "foo5"), new Entry<>(3, "foo_31"),
        new Entry<>(7, "foo7")});
  }

}