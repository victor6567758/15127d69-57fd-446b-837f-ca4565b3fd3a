package com.alvaria.test.pqueue.util.tree.augmented;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import java.util.stream.StreamSupport;
import org.junit.jupiter.api.Test;

class EntryTreeTest {

  @Test
  void vanillaItemRankTest() {
    EntryTree<Integer, String> tree = new EntryTree<>();
    tree.add(1, "foo1");
    tree.add(3, "foo2");
    tree.add(5, "foo3");

    assertThat(tree.getItemWithRank(0).getKey()).isEqualTo(1);
    assertThat(tree.getItemWithRank(1).getKey()).isEqualTo(3);
    assertThat(tree.getItemWithRank(2).getKey()).isEqualTo(5);

  }

  @Test
  void vanillaRankByItemTest() {
    EntryTree<Integer, String> tree = new EntryTree<>();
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
    EntryTree<Integer, String> tree = new EntryTree<>();
    tree.add(5, "foo1");
    tree.add(1, "foo2");
    tree.add(3, "foo1");

    assertThat(tree.getRankByItem(1)).isEqualTo(0);
    assertThat(tree.getRankByItem(3)).isEqualTo(1);
    assertThat(tree.getRankByItem(5)).isEqualTo(2);

  }

  @Test
  void vanillaIterableTest() {
    EntryTree<Integer, String> tree = new EntryTree<>();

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
  void vanillaNestedTreeTest() {
    EntryNestedTree<Integer, EntryTree<Integer, String>> tree = new EntryNestedTree<>();

    EntryTree<Integer, String> subtree1 = new EntryTree<>();
    subtree1.add(1, "foo11");

    EntryTree<Integer, String> subtree2 = new EntryTree<>();
    subtree2.add(0, "foo21");
    subtree2.add(3, "foo22");

    EntryTree<Integer, String> subtree3 = new EntryTree<>();
    subtree3.add(8, "foo31");
    subtree3.add(15, "foo32");
    subtree3.add(6, "foo33");

    tree.add(1, subtree1);
    tree.add(5, subtree2);
    tree.add(7, subtree3);

    int rank2_1 = tree.getRankByItem2(1);
    assertThat(rank2_1).isEqualTo(0);

    int rank5_1 = tree.getRankByItem2(5);
    assertThat(rank5_1).isEqualTo(1);

    int rank7_1 = tree.getRankByItem2(7);
    assertThat(rank7_1).isEqualTo(3);

  }

  @Test
  void nestedTreeTest() {
    EntryNestedTree<Integer, EntryTree<Integer, String>> tree = new EntryNestedTree<>();

    EntryTree<Integer, String> subtree1 = new EntryTree<>();
    subtree1.add(1, "foo11");
    subtree1.add(2, "m");

    EntryTree<Integer, String> subtree2 = new EntryTree<>();
    subtree2.add(0, "foo21");

    EntryTree<Integer, String> subtree3 = new EntryTree<>();
    subtree3.add(8, "foo31");
    subtree3.add(15, "foo32");
    subtree3.add(6, "foo33");
    subtree3.add(6, "foo33");

    tree.add(1, subtree1);
    tree.add(5, subtree2);
    tree.add(7, subtree3);

    int rank2_1 = tree.getRankByItem2(1);
    assertThat(rank2_1).isEqualTo(0);

    int rank5_1 = tree.getRankByItem2(5);
    assertThat(rank5_1).isEqualTo(2);

    int rank7_1 = tree.getRankByItem2(7);
    assertThat(rank7_1).isEqualTo(3);

  }

  @Test
  void nestedTreeFullRankTest() {
    EntryNestedTree<Integer, EntryTree<Integer, String>> tree = new EntryNestedTree<>();

    EntryTree<Integer, String> subtree1 = new EntryTree<>();
    subtree1.add(1, "foo11");
    subtree1.add(2, "m");

    EntryTree<Integer, String> subtree2 = new EntryTree<>();
    subtree2.add(6, "foo33");
    subtree2.add(0, "foo21");

    EntryTree<Integer, String> subtree3 = new EntryTree<>();
    subtree3.add(8, "foo31");
    subtree3.add(15, "foo32");
    subtree3.add(6, "foo33");

    tree.add(0, subtree1);
    tree.add(5, subtree2);
    tree.add(7, subtree3);

    int rankSubtree2_6 = subtree2.getRankByItem(6);
    int rankSubtree2 = tree.getRankByItem2(5);
    assertThat(rankSubtree2 + rankSubtree2_6).isEqualTo(3);

    int rankSubtree3_8 = subtree3.getRankByItem(8);
    int rankSubtree3 = tree.getRankByItem2(7);
    assertThat(rankSubtree3 + rankSubtree3_8).isEqualTo(5);
  }

  @Test
  void nestedTreeFullRankTreeModificationsTest() {
    EntryNestedTree<Integer, EntryTree<Integer, String>> tree = new EntryNestedTree<>();

    EntryTree<Integer, String> subtree1 = new EntryTree<>();

    // 1, 3
    subtree1.add(1, "foo11");
    subtree1.add(2, "m");
    subtree1.add(3, "m2");
    subtree1.remove(2);

    // 0, 1, 6
    EntryTree<Integer, String> subtree2 = new EntryTree<>();
    subtree2.add(6, "foo33");
    subtree2.add(0, "foo21");
    subtree2.remove(0);
    subtree2.add(1, "foo212");

    // 6, 7, 14
    EntryTree<Integer, String> subtree3 = new EntryTree<>();
    subtree3.add(8, "foo31");
    subtree3.add(15, "foo32");
    subtree3.add(6, "foo33");
    subtree3.add(7, "foo33");
    subtree3.remove(15);
    subtree3.remove(8);
    subtree3.add(14, "foo3214");

    // 0, 7, 9
    tree.add(0, subtree1);
    tree.add(5, subtree2);
    tree.add(7, subtree3);
    tree.remove(5);
    tree.add(9, subtree2);

  }


}