package com.alvaria.test.pqueue.service;

import com.alvaria.test.pqueue.model.OrderCategory;
import com.alvaria.test.pqueue.model.QueueData;
import com.alvaria.test.pqueue.util.Util;
import com.alvaria.test.pqueue.util.tree.augmented.Entry;
import com.alvaria.test.pqueue.util.tree.augmented.NestedTree;
import com.alvaria.test.pqueue.util.tree.augmented.Tree;
import com.google.common.annotations.VisibleForTesting;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class GlobalPriorityQueueServiceImpl implements GlobalPriorityQueueService {

  private final static int[][] INTERNAL_PRIORITIES=  {
      // MANAGEMENT, PRIORITY, VIP, NORMAL
      {Integer.MIN_VALUE, 1, Integer.MIN_VALUE + 1, 2}, // 1..2
      {Integer.MIN_VALUE, 2, Integer.MIN_VALUE + 1, 2}, // 3
      {Integer.MIN_VALUE, 2, Integer.MIN_VALUE + 1, 1}, // 4..9
      {Integer.MIN_VALUE, 2, Integer.MIN_VALUE + 1, 2}, // 10
      {Integer.MIN_VALUE, 1, Integer.MIN_VALUE + 1, 2}  // 11..
  };

  private final NestedTree<Integer, QueueData, Tree<QueueData, Integer>> tree = new NestedTree<>();

  private int startSec = -1;

  private int curN = -1;

  private int prevN = -1;

  @Override
  public synchronized void enqueue(QueueData queueData) {
    proceedTime(queueData.getEnqueueTimeSec());

    if (queueData.getId() < 1) {
      throw new IllegalArgumentException("ID must be greater than 0");
    }

    int curIntPriority = resolveInternalPriority(curN, QueueData.getOrderCategory(queueData));
    Entry<Integer, Tree<QueueData, Integer>> subtreeEntry = tree.findByKey(curIntPriority);
    if (subtreeEntry == null) {
      subtreeEntry = tree.add(curIntPriority, new Tree<>());
    }

    subtreeEntry.getValue().insertIfEmpty(queueData, (key) -> -1);
  }

  @Override
  public synchronized QueueData dequeue(int curTimeEpochSec) {

    proceedTime(curTimeEpochSec);

    Tree<QueueData, Integer> subtree = tree.min().getValue();
    Entry<QueueData, Integer> minVal = subtree.removeMinElement();
    return minVal.getKey();
  }

  @Override
  public synchronized List<Long> getIdListSortedByPriority(int curTimeEpochSec) {

    proceedTime(curTimeEpochSec);

    List<Long> result = new ArrayList<>();
    return List.of();
  }

  @Override
  public void remove(long id) {

  }

  @Override
  public int getPosition(long id, int curTimeEpochSec) {
    return 0;
  }

  @Override
  public double getAverageWaitTime(int curTimeEpochSec) {
    return 0;
  }

  @Override
  public void clear() {

  }

  private void proceedTime(int curTimeEpochSec) {
    if (startSec ==-1) {
      throw new IllegalArgumentException("Did you forget to call initialize(...)?");
    }
    int curTimeSec = getCurrentOperationTimeSec();
    if (curTimeEpochSec < startSec || curTimeEpochSec > curTimeSec) {
      throw new IllegalArgumentException(String.format(
          "Request time: %s must not be less than start time: %s and not be greater than current time %s",
          Util.epochSecondToString(curTimeEpochSec),
          Util.epochSecondToString(startSec),
          Util.epochSecondToString(curTimeSec)));
    }

    int newCurN = curTimeEpochSec - startSec;
    if (curN != newCurN) {
      advanceTime();

      prevN = curN;
      curN = curTimeEpochSec - startSec;
      log.info("New time points: prev - {}, current - {}", prevN, curN);
    }
  }

  @VisibleForTesting
  public int getCurrentStartTimeSec() {
    return Util.getNowCurrentEpochSeconds();
  }

  @VisibleForTesting
  public int getCurrentOperationTimeSec() {
    return Util.getNowCurrentEpochSeconds();
  }

  @Override
  public void initialize(int curTimeEpochSec) {
    startSec = curTimeEpochSec;
    prevN = 0;
    curN = 1;
  }

  private int resolveInternalPriority(int n, OrderCategory category) {
    return INTERNAL_PRIORITIES[n][category.getIdx()];
  }

  private void advanceTime() {
    if (prevN  == 0 && curN >= 1 ) {

    } else if (prevN == 2 && curN == 3) {

    } else if (prevN == 3 && curN >= 4) {

    } else if (prevN == 8 && curN == 10) {

    } else if (prevN == 10 && curN >= 11) {

    }
  }



}
