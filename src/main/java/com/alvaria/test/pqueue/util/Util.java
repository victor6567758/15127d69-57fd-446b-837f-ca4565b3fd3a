package com.alvaria.test.pqueue.util;

import com.alvaria.test.pqueue.model.QueueData;
import com.alvaria.test.pqueue.util.tree.augmented.Entry;
import com.alvaria.test.pqueue.util.tree.augmented.NestedTree;
import com.alvaria.test.pqueue.util.tree.augmented.Tree;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import lombok.experimental.UtilityClass;

@UtilityClass
public class Util {

  public static int getNowCurrentEpochSeconds() {
    return getSeconds(LocalDateTime.now());
  }

  public static int getSeconds(LocalDateTime localDateTime) {
    return (int) localDateTime.atZone(ZoneId.systemDefault()).toEpochSecond();
  }

  public static String epochSecondToString(int epochSec) {
    return Instant.ofEpochSecond(epochSec).atZone(ZoneId.systemDefault()).format(
        DateTimeFormatter.ISO_LOCAL_DATE_TIME);
  }


  public static <KE extends Comparable<? super KE>, KI extends Comparable<? super KI>, T> Tree<KI, T> mergeTwoEntries(
      NestedTree<KE, KI, Tree<KI, T>> tree,
      KE key1, KE key2) {

    if (key1.equals(key2)) {
      throw new IllegalArgumentException("Cannot merge two entries with the same keys: " + key1);
    }

    Tree<KI, T> newTree = new Tree<>();

    Entry<KE, Tree<KI, T>> subTree1 = tree.findByKey(key1);
    Entry<KE, Tree<KI, T>> subTree2 = tree.findByKey(key2);

    if (subTree1 != null && subTree1.getValue() != null) {
      for (Entry<KI, T> e : subTree1.getValue()) {
        newTree.add(e.getKey(), e.getValue());
      }
    }

    if (subTree2 != null && subTree2.getValue() != null) {
      for (Entry<KI, T> e : subTree2.getValue()) {
        newTree.add(e.getKey(), e.getValue());
      }
    }

    return newTree;
  }


}
