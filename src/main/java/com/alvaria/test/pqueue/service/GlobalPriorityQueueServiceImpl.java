package com.alvaria.test.pqueue.service;

import com.alvaria.test.pqueue.model.QueueData;
import com.alvaria.test.pqueue.util.Util;
import com.alvaria.test.pqueue.util.tree.augmented.Entry;
import com.alvaria.test.pqueue.util.tree.augmented.NestedTree;
import com.alvaria.test.pqueue.util.tree.augmented.Tree;
import com.google.common.annotations.VisibleForTesting;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class GlobalPriorityQueueServiceImpl implements GlobalPriorityQueueService {


  @RequiredArgsConstructor
  @Getter
  private static class RemovedEntry {
    private final int internalPriority;
    private final Entry<QueueData, Integer> removedEntry;
    private final Tree<QueueData, Integer> removedTree;
  }

  private final Map<Integer, Long> sumEnqueueTime = new HashMap<>();
  private final Map<Long, QueueData> idDataMap = new HashMap<>();
  private final NestedTree<Integer, QueueData, Tree<QueueData, Integer>> tree = new NestedTree<>();

  @VisibleForTesting
  @Getter
  private int startSec = -1;

  @VisibleForTesting
  @Getter
  private int curSeconds = -1;

  @VisibleForTesting
  @Getter
  private int prevSeconds = -1;

  public GlobalPriorityQueueServiceImpl() {

  }

  @Override
  public synchronized void enqueue(QueueData queueData) {
    proceedTime(queueData.getEnqueueTimeSec());

    if (queueData.getId() < 1) {
      throw new IllegalArgumentException("ID must be greater than 0");
    }

    long timeInQueue = queueData.getEnqueueTimeSec() - startSec;
    if (timeInQueue < 0) {
      throw new IllegalArgumentException("Invalid time in queue: " + timeInQueue);
    }
    queueData.setTimeInQueueSec(timeInQueue);

  }

  @Override
  public synchronized QueueData dequeue(int curTimeEpochSec) {

    proceedTime(curTimeEpochSec);

    RemovedEntry removedEntry = removeFirstMinEntry();
    int curIntPriority = removedEntry.getInternalPriority();

    tree.remove(curIntPriority);
    tree.add(curIntPriority, removedEntry.getRemovedTree());

    QueueData removed = idDataMap.remove(removedEntry.getRemovedEntry().getKey().getId());
    if (removed == null) {
      throw new IllegalArgumentException("Data with Key " + removedEntry.getRemovedEntry().getKey().getId() + " not found");
    }

    long existingSum = sumEnqueueTime.getOrDefault(curIntPriority, 0L);
    sumEnqueueTime.put(curIntPriority, existingSum - removed.getEnqueueTimeSec());

    if (log.isDebugEnabled()) {
      log.debug("Dequeued element with internal priority: {}, contract priority: {}, element: {}, curN: {}",
          curIntPriority, QueueData.getPriority(removed.getOrderCategory(), curSeconds), removed,
          curSeconds);
    }

    return removed;
  }


  @Override
  public synchronized List<Long> getIdListSortedByPriority(int curTimeEpochSec) {

    proceedTime(curTimeEpochSec);

    List<Long> result = new ArrayList<>();
    for (Entry<Integer, Tree<QueueData, Integer>> upValue : tree) {
      if (log.isDebugEnabled()) {
        log.debug("Subtree of the priority: {} has size: {}", upValue.getKey(),
            upValue.getValue().size());
      }

      for (Entry<QueueData, Integer> inValue : upValue.getValue()) {
        result.add(inValue.getKey().getId());
      }
    }

    return result;
  }

  @VisibleForTesting
  void debugQueueOutput() {
    log.debug("---- debug started ----");
    log.debug("PrevN: {}, CurN: {}", prevSeconds, curSeconds);

    for (Entry<Integer, Tree<QueueData, Integer>> upValue : tree) {
      log.debug("Subtree of the priority: {} has size: {}", upValue.getKey(),
          upValue.getValue().size());

      for (Entry<QueueData, Integer> inValue : upValue.getValue()) {
        log.debug("Internal priority: {}, Contract priority: {}, queue data: {}",
            upValue.getKey(),
            QueueData.getPriority(inValue.getKey().getOrderCategory(), curSeconds),
            inValue.getKey());
      }
    }

    if (log.isDebugEnabled()) {
      log.debug("---- debug finished ----");
    }
  }


  @Override
  public synchronized void remove(long id, int curTimeEpochSec) {

    proceedTime(curTimeEpochSec);

    QueueData queueDataToRemove = idDataMap.get(id);
    if (queueDataToRemove == null) {
      throw new IllegalArgumentException("Data with Key " + id + " not found");
    }


  }


  @Override
  public synchronized int getPosition(long id, int curTimeEpochSec) {
    proceedTime(curTimeEpochSec);

    QueueData queueData = idDataMap.get(id);
    if (queueData == null) {
      throw new IllegalArgumentException("Data with Key " + id + " not found");
    }

    return -1;
  }

  @Override
  public synchronized double getAverageWaitTime(int curTimeEpochSec) {
    return 0;
  }

  @Override
  public synchronized void clear() {

  }

  @Override
  public synchronized void initialize(int curTimeEpochSec) {
    if (curSeconds != -1) {
      throw new IllegalArgumentException("Initialized to be called firstly");
    }
    startSec = curTimeEpochSec;
    prevSeconds = -1;
    curSeconds = 0;
  }

  @VisibleForTesting
  void reset() {
    clear();

    startSec = -1;
    curSeconds = -1;
    prevSeconds = -1;
  }

  private RemovedEntry removeFirstMinEntry() {
    for (Entry<Integer, Tree<QueueData, Integer>> upValue : tree) {
      if (upValue.getValue().size() > 0) {
        return new RemovedEntry(upValue.getKey(), upValue.getValue().removeMinElement(), upValue.getValue());
      }
    }
    throw new IllegalArgumentException("Empty tree");
  }

  private boolean removeHelper(QueueData queueData, int intPriority) {
    Entry<Integer, Tree<QueueData, Integer>> subtreeEntry = tree.findByKey(intPriority);
    if (subtreeEntry != null) {
      subtreeEntry = tree.remove(intPriority);
      subtreeEntry.getValue().removeNoException(queueData);
      tree.add(intPriority, subtreeEntry.getValue());
      return true;
    } else {
      return false;
    }
  }

  private void proceedTime(int curTimeEpochSec) {
    if (startSec == -1) {
      throw new IllegalArgumentException("Did you forget to call initialize(...)?");
    }

    if (curTimeEpochSec < startSec) {
      throw new IllegalArgumentException(String.format(
          "Request time: %s must not be less than start time: %s",
          Util.epochSecondToString(curTimeEpochSec),
          Util.epochSecondToString(startSec)));
    }

    int newCurN = curTimeEpochSec - startSec;
    if (newCurN == 0) {
      throw new IllegalArgumentException(
          "Time should start from the next second from initialization");
    }

    if (curSeconds != newCurN) {
      prevSeconds = curSeconds;
      curSeconds = newCurN;
      if (log.isDebugEnabled()) {
        log.debug("New time points: prev: {}, current: {}", prevSeconds, curSeconds);
      }

      advanceTime();

    }
  }



  private void advanceTime() {


  }


  private void unmergeTrees(Tree<QueueData, Integer> priorityTree,
      Tree<QueueData, Integer> normalTree) {

  }

  private Tree<QueueData, Integer> mergeTrees(int priority1, int priority2) {
    return Util.mergeTwoEntries(tree, priority1, priority2);
  }


}
