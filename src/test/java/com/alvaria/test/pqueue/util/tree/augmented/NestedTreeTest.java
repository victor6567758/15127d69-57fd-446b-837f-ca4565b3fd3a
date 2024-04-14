package com.alvaria.test.pqueue.util.tree.augmented;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import org.junit.jupiter.api.Test;

class NestedTreeTest {

  @Test
  void vanillaNestedTreeTest() {
    NestedTree<Integer, Integer, Tree<Integer, String>> tree = new NestedTree<>();

    Tree<Integer, String> subtree1 = new Tree<>();
    subtree1.add(1, "foo11");

    Tree<Integer, String> subtree2 = new Tree<>();
    subtree2.add(0, "foo21");
    subtree2.add(3, "foo22");

    Tree<Integer, String> subtree3 = new Tree<>();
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
    NestedTree<Integer, Integer, Tree<Integer, String>> tree = new NestedTree<>();

    Tree<Integer, String> subtree1 = new Tree<>();
    subtree1.add(1, "foo11");
    subtree1.add(2, "m");

    Tree<Integer, String> subtree2 = new Tree<>();
    subtree2.add(0, "foo21");

    Tree<Integer, String> subtree3 = new Tree<>();
    subtree3.add(8, "foo31");
    subtree3.add(15, "foo32");
    subtree3.add(6, "foo33");
    subtree3.add(7, "foo33");

    Tree<Integer, String> subtree4 = new Tree<>();
    subtree4.add(1, "foo11");
    subtree4.add(10, "foo410");

    tree.add(1, subtree1);
    tree.add(5, subtree2);
    tree.add(7, subtree3);
    tree.add(10, subtree4);

    int rank2_1 = tree.getRankByItem2(1);
    assertThat(rank2_1).isEqualTo(0);

    int rank5_1 = tree.getRankByItem2(5);
    assertThat(rank5_1).isEqualTo(2);

    int rank7_1 = tree.getRankByItem2(7);
    assertThat(rank7_1).isEqualTo(3);

    int rank10_1 = tree.getRankByItem2(10);
    assertThat(rank10_1).isEqualTo(7);

  }


  @Test
  void nestedTreeFullRankTest() {
    NestedTree<Integer, Integer, Tree<Integer, String>> tree = new NestedTree<>();

    Tree<Integer, String> subtree1 = new Tree<>();
    subtree1.add(1, "foo11");
    subtree1.add(2, "m");

    Tree<Integer, String> subtree2 = new Tree<>();
    subtree2.add(6, "foo33");
    subtree2.add(0, "foo21");

    Tree<Integer, String> subtree3 = new Tree<>();
    subtree3.add(8, "foo31");
    subtree3.add(15, "foo32");
    subtree3.add(6, "foo33");

    tree.add(0, subtree1);
    tree.add(5, subtree2);
    tree.add(7, subtree3);

    assertThat(tree.getFullRank(5, 6)).isEqualTo(3);
    assertThat(tree.getFullRank(7, 8)).isEqualTo(5);
  }

  @Test
  void nestedTreeFullRankTreeModificationsTest() {
    NestedTree<Integer, Integer, Tree<Integer, String>> tree = new NestedTree<>();

    Tree<Integer, String> subtree1 = new Tree<>();

    // 1, 3
    subtree1.add(1, "foo11");
    subtree1.add(2, "m");
    subtree1.add(3, "m2");
    subtree1.remove(2);

    // 1, 6
    Tree<Integer, String> subtree2 = new Tree<>();
    subtree2.add(6, "foo33");
    subtree2.add(0, "foo21");
    subtree2.remove(0);
    subtree2.add(1, "foo212");

    // 6, 7, 14
    Tree<Integer, String> subtree3 = new Tree<>();
    subtree3.add(8, "foo31");
    subtree3.add(15, "foo32");
    subtree3.add(6, "foo33");
    subtree3.add(7, "foo33");
    subtree3.remove(15);
    subtree3.remove(8);
    subtree3.add(14, "foo3214");

    // 0 (s1), 7(s3), 9(s2)
    tree.add(0, subtree1);
    tree.add(5, subtree2);
    tree.add(7, subtree3);
    tree.remove(5);
    tree.add(9, subtree2);

    assertThat(tree.getRankByItem(0)).isEqualTo(0);
    assertThat(tree.getRankByItem(7)).isEqualTo(1);
    assertThat(tree.getRankByItem(9)).isEqualTo(2);

    assertThat(tree.getRankByItem2(0)).isEqualTo(0);
    assertThat(tree.getRankByItem2(7)).isEqualTo(2);
    assertThat(tree.getRankByItem2(9)).isEqualTo(5);

    assertThat(tree.getFullRank(7, 7)).isEqualTo(3);

  }

  @Test
  void nestedTreeFullRankRemoveItemsTest() {
    NestedTree<Integer, Integer, Tree<Integer, String>> tree = new NestedTree<>();

    Tree<Integer, String> subtree1 = new Tree<>();
    subtree1.add(1, "foo11");
    subtree1.add(2, "m");
    subtree1.add(3, "m2");

    Tree<Integer, String> subtree2 = new Tree<>();
    subtree2.add(6, "foo33");
    subtree2.add(0, "foo21");

    tree.add(0, subtree1);
    tree.add(5, subtree2);

    assertThat(tree.getFullRank(0, 2)).isEqualTo(1);
    assertThat(tree.getFullRank(5, 6)).isEqualTo(4);

    subtree2.remove(0);
    assertThat(tree.getFullRank(0, 1)).isEqualTo(0);
    assertThat(tree.getFullRank(0, 2)).isEqualTo(1);
    assertThat(tree.getFullRank(0, 3)).isEqualTo(2);
    assertThat(tree.getFullRank(5, 6)).isEqualTo(3);


  }

  @Test
  void nestedTreeFullRankAddItemsTest() {
    NestedTree<Integer, Integer, Tree<Integer, String>> tree = new NestedTree<>();

    Tree<Integer, String> subtree1 = new Tree<>();
    subtree1.add(1, "foo11");
    subtree1.add(2, "m");
    subtree1.add(3, "m2");

    Tree<Integer, String> subtree2 = new Tree<>();
    subtree2.add(6, "foo33");
    subtree2.add(0, "foo21");

    tree.add(0, subtree1);
    tree.add(5, subtree2);

    assertThat(tree.getFullRank(0, 2)).isEqualTo(1);

    assertThat(tree.getFullRank(5, 0)).isEqualTo(3);
    assertThat(tree.getFullRank(5, 6)).isEqualTo(4);

    // 0, 1, 6
    subtree2.add(1, "foo21");

    assertThat(tree.getFullRank(0, 1)).isEqualTo(0);
    assertThat(tree.getFullRank(0, 2)).isEqualTo(1);
    assertThat(tree.getFullRank(0, 3)).isEqualTo(2);

    assertThat(tree.getFullRank(5, 0)).isEqualTo(3);
    assertThat(tree.getFullRank(5, 1)).isEqualTo(4);
    assertThat(tree.getFullRank(5, 6)).isEqualTo(5);

  }

  @Test
  void nestedTreeFullRankRemoveItemsAdvancedTest() {
    NestedTree<Integer, Integer, Tree<Integer, String>> tree = new NestedTree<>();

    Tree<Integer, String> subtree1 = new Tree<>();
    subtree1.add(1, "foo11");
    subtree1.add(2, "m");
    subtree1.add(3, "m2");

    Tree<Integer, String> subtree2 = new Tree<>();
    subtree2.add(6, "foo33");
    subtree2.add(0, "foo21");

    Tree<Integer, String> subtree3 = new Tree<>();
    subtree3.add(6, "foo33");
    subtree3.add(0, "foo33");
    subtree3.add(1, "foo34");

    tree.add(0, subtree1);
    tree.add(5, subtree2);
    tree.add(9, subtree3);

    assertThat(tree.getFullRank(0, 1)).isEqualTo(0);
    assertThat(tree.getFullRank(0, 2)).isEqualTo(1);
    assertThat(tree.getFullRank(0, 3)).isEqualTo(2);

    assertThat(tree.getFullRank(5, 0)).isEqualTo(3);
    assertThat(tree.getFullRank(5, 6)).isEqualTo(4);

    assertThat(tree.getFullRank(9, 0)).isEqualTo(5);
    assertThat(tree.getFullRank(9, 1)).isEqualTo(6);
    assertThat(tree.getFullRank(9, 6)).isEqualTo(7);

    subtree2.remove(6);

    tree.remove(5);
    tree.add(5, subtree2);

    assertThat(tree.getFullRank(0, 1)).isEqualTo(0);
    assertThat(tree.getFullRank(0, 2)).isEqualTo(1);
    assertThat(tree.getFullRank(0, 3)).isEqualTo(2);

    assertThat(tree.getFullRank(5, 0)).isEqualTo(3);

    assertThat(tree.getFullRank(9, 0)).isEqualTo(4);
    assertThat(tree.getFullRank(9, 1)).isEqualTo(5);
    assertThat(tree.getFullRank(9, 6)).isEqualTo(6);


  }

  @Test
  void nestedTreeFlipVanillaTest() {
    NestedTree<Integer, Integer, Tree<Integer, String>> tree = new NestedTree<>();

    Tree<Integer, String> subtree1 = new Tree<>();
    subtree1.add(1, "foo11");
    subtree1.add(2, "m");
    subtree1.add(3, "m2");

    Tree<Integer, String> subtree2 = new Tree<>();
    subtree2.add(6, "foo33");
    subtree2.add(0, "foo21");

    Tree<Integer, String> subtree3 = new Tree<>();
    subtree3.add(6, "foo33");
    subtree3.add(0, "foo33");
    subtree3.add(1, "foo34");
    subtree3.add(5, "foo35");

    tree.add(0, subtree1);
    tree.add(5, subtree2);
    tree.add(9, subtree3);

    assertThat(tree.getFullRank(0, 1)).isEqualTo(0);
    assertThat(tree.getFullRank(0, 2)).isEqualTo(1);
    assertThat(tree.getFullRank(0, 3)).isEqualTo(2);

    assertThat(tree.getFullRank(5, 0)).isEqualTo(3);
    assertThat(tree.getFullRank(5, 6)).isEqualTo(4);

    assertThat(tree.getFullRank(9, 0)).isEqualTo(5);
    assertThat(tree.getFullRank(9, 1)).isEqualTo(6);
    assertThat(tree.getFullRank(9, 5)).isEqualTo(7);
    assertThat(tree.getFullRank(9, 6)).isEqualTo(8);

    // flip 1& 3
    tree.flipSubtrees(9, 0);

    assertThat(tree.getFullRank(0, 0)).isEqualTo(0);
    assertThat(tree.getFullRank(0, 1)).isEqualTo(1);
    assertThat(tree.getFullRank(0, 5)).isEqualTo(2);
    assertThat(tree.getFullRank(0, 6)).isEqualTo(3);

    assertThat(tree.getFullRank(5, 0)).isEqualTo(4);
    assertThat(tree.getFullRank(5, 6)).isEqualTo(5);

    assertThat(tree.getFullRank(9, 1)).isEqualTo(6);
    assertThat(tree.getFullRank(9, 2)).isEqualTo(7);
    assertThat(tree.getFullRank(9, 3)).isEqualTo(8);

  }

  @Test
  void nestedTreeFullRankAddItemsAdvancedTest() {
    NestedTree<Integer, Integer, Tree<Integer, String>> tree = new NestedTree<>();

    Tree<Integer, String> subtree1 = new Tree<>();
    subtree1.add(1, "foo11");
    subtree1.add(2, "m");
    subtree1.add(3, "m2");

    Tree<Integer, String> subtree2 = new Tree<>();
    subtree2.add(6, "foo33");
    subtree2.add(0, "foo21");

    Tree<Integer, String> subtree3 = new Tree<>();
    subtree3.add(6, "foo33");
    subtree3.add(0, "foo33");
    subtree3.add(1, "foo34");

    tree.add(0, subtree1);
    tree.add(5, subtree2);
    tree.add(9, subtree3);

    assertThat(tree.getFullRank(0, 1)).isEqualTo(0);
    assertThat(tree.getFullRank(0, 2)).isEqualTo(1);
    assertThat(tree.getFullRank(0, 3)).isEqualTo(2);

    assertThat(tree.getFullRank(5, 0)).isEqualTo(3);
    assertThat(tree.getFullRank(5, 6)).isEqualTo(4);

    assertThat(tree.getFullRank(9, 0)).isEqualTo(5);
    assertThat(tree.getFullRank(9, 1)).isEqualTo(6);
    assertThat(tree.getFullRank(9, 6)).isEqualTo(7);

    //
    subtree2.add(1, "foo21");
    subtree3.add(5, "foo34");
    subtree1.remove(2);

    //

    tree.remove(0);
    tree.add(0, subtree1);

    tree.remove(5);
    tree.add(5, subtree2);


    tree.remove(9);
    tree.add(9, subtree3);


    //

    // 1, 3
    assertThat(tree.getFullRank(0, 1)).isEqualTo(0);
    assertThat(tree.getFullRank(0, 3)).isEqualTo(1);

    // 0, 1, 6
    assertThat(tree.getFullRank(5, 0)).isEqualTo(2);
    assertThat(tree.getFullRank(5, 1)).isEqualTo(3);
    assertThat(tree.getFullRank(5, 6)).isEqualTo(4);

    // 0, 1, 5, 6
    assertThat(tree.getFullRank(9, 0)).isEqualTo(5);
    assertThat(tree.getFullRank(9, 1)).isEqualTo(6);
    assertThat(tree.getFullRank(9, 5)).isEqualTo(7);
    assertThat(tree.getFullRank(9, 6)).isEqualTo(8);

  }
}