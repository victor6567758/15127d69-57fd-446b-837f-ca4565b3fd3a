package com.alvaria.test.pqueue.service;

import com.alvaria.test.pqueue.model.OrderCategory;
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
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class GlobalPriorityQueueServiceImpl implements GlobalPriorityQueueService {

  private static final int MANAGEMENT_INTERNAL_PRIORITY = Integer.MIN_VALUE;
  private static final int VIP_INTERNAL_PRIORITY = Integer.MIN_VALUE + 1;
  private static final int INTERNAL_PRIORITY2 = 2;
  private static final int INTERNAL_PRIORITY1 = 1;

  private final static int[][] INTERNAL_PRIORITIES = {
      // MANAGEMENT, PRIORITY, VIP, NORMAL
      {MANAGEMENT_INTERNAL_PRIORITY, INTERNAL_PRIORITY1, VIP_INTERNAL_PRIORITY, INTERNAL_PRIORITY2},
      // 1..2
      {MANAGEMENT_INTERNAL_PRIORITY, INTERNAL_PRIORITY2, VIP_INTERNAL_PRIORITY, INTERNAL_PRIORITY2},
      // 3
      {MANAGEMENT_INTERNAL_PRIORITY, INTERNAL_PRIORITY2, VIP_INTERNAL_PRIORITY, INTERNAL_PRIORITY1},
      // 4..9
      {MANAGEMENT_INTERNAL_PRIORITY, INTERNAL_PRIORITY2, VIP_INTERNAL_PRIORITY, INTERNAL_PRIORITY2},
      // 10
      {MANAGEMENT_INTERNAL_PRIORITY, INTERNAL_PRIORITY1, VIP_INTERNAL_PRIORITY, INTERNAL_PRIORITY2}
      // 11..
  };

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

  private int startSec = -1;

  private int curN = -1;

  private int prevN = -1;

  public GlobalPriorityQueueServiceImpl() {
    IntStream.of(MANAGEMENT_INTERNAL_PRIORITY, VIP_INTERNAL_PRIORITY,
        INTERNAL_PRIORITY2, INTERNAL_PRIORITY1).forEach(intPriority ->
        tree.add(intPriority, new Tree<>()));
    int t = 0;
  }

  @Override
  public synchronized void enqueue(QueueData queueData) {
    proceedTime(queueData.getEnqueueTimeSec());

    if (queueData.getId() < 1) {
      throw new IllegalArgumentException("ID must be greater than 0");
    }

    QueueData prevQueueData = idDataMap.putIfAbsent(queueData.getId(), queueData);
    if (prevQueueData != null) {
      throw new IllegalArgumentException("ID already exists: " + queueData.getId());
    }

    int curIntPriority = resolveInternalPriority(curN, queueData.getOrderCategory());

    Entry<Integer, Tree<QueueData, Integer>> subtreeEntry = tree.remove(curIntPriority);
    subtreeEntry.getValue().insertIfEmpty(queueData, (key) -> -1);
    tree.add(curIntPriority, subtreeEntry.getValue());

    long existingSum = sumEnqueueTime.getOrDefault(curIntPriority, 0L);
    sumEnqueueTime.put(curIntPriority, existingSum + queueData.getEnqueueTimeSec());

    if (log.isDebugEnabled()) {
      debugQueueOutput();
    }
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
          curIntPriority, QueueData.getPriority(removed.getOrderCategory(), curN), removed, curN);
    }

    return removed;
  }

  private RemovedEntry removeFirstMinEntry() {
    for (Entry<Integer, Tree<QueueData, Integer>> upValue : tree) {
      if (upValue.getValue().size() > 0) {
        return new RemovedEntry(upValue.getKey(), upValue.getValue().removeMinElement(), upValue.getValue());
      }
    }
    throw new IllegalArgumentException("Empty tree");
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
    log.debug("PrevN: {}, CurN: {}", prevN, curN);

    for (Entry<Integer, Tree<QueueData, Integer>> upValue : tree) {
      log.debug("Subtree of the priority: {} has size: {}", upValue.getKey(),
          upValue.getValue().size());

      for (Entry<QueueData, Integer> inValue : upValue.getValue()) {
        log.debug("Internal priority: {}, Contract priority: {}, queue data: {}",
            upValue.getKey(),
            QueueData.getPriority(inValue.getKey().getOrderCategory(), curN),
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

    int curIntPriority = resolveInternalPriority(curN, queueDataToRemove.getOrderCategory());
    if (removeHelper(queueDataToRemove, curIntPriority)) {

      long existingSum = sumEnqueueTime.getOrDefault(curIntPriority, 0L);
      sumEnqueueTime.put(curIntPriority, existingSum - queueDataToRemove.getEnqueueTimeSec());

      return;
    }

    throw new IllegalArgumentException("Cannot remove data with Key " + id);

  }


  @Override
  public synchronized int getPosition(long id, int curTimeEpochSec) {
    proceedTime(curTimeEpochSec);

    QueueData queueData = idDataMap.get(id);
    if (queueData == null) {
      throw new IllegalArgumentException("Data with Key " + id + " not found");
    }

    int curIntPriority = resolveInternalPriority(curN, queueData.getOrderCategory());
    return tree.getFullRank(curIntPriority, queueData);

  }

  @Override
  public synchronized double getAverageWaitTime(int curTimeEpochSec) {

    Entry<Integer, Tree<QueueData, Integer>> subTree1 = tree.findByKey(INTERNAL_PRIORITY1);
    Entry<Integer, Tree<QueueData, Integer>> subTree2 = tree.findByKey(INTERNAL_PRIORITY2);
    Entry<Integer, Tree<QueueData, Integer>> subTree3 = tree.findByKey(
        MANAGEMENT_INTERNAL_PRIORITY);
    Entry<Integer, Tree<QueueData, Integer>> subTree4 = tree.findByKey(VIP_INTERNAL_PRIORITY);

    int size = subTree1.getValue().size() +
        subTree2.getValue().size() + subTree3.getValue().size() + subTree4.getValue().size();

    if (size == 0) {
      throw new IllegalArgumentException("No data found");
    }

    long totalSum = sumEnqueueTime.values().stream().mapToLong(Long::longValue).sum();
    return (double) ((long)curTimeEpochSec * size - totalSum) / size;
  }

  @Override
  public synchronized void clear() {
    idDataMap.clear();
    IntStream.of(MANAGEMENT_INTERNAL_PRIORITY, VIP_INTERNAL_PRIORITY,
        INTERNAL_PRIORITY2, INTERNAL_PRIORITY1).forEach(intPriority -> {
      tree.removeNoException(intPriority);
      tree.add(intPriority, new Tree<>());
    });
  }

  @Override
  public synchronized void initialize(int curTimeEpochSec) {
    if (curN != -1) {
      throw new IllegalArgumentException("Initialized to be called firstly");
    }
    startSec = curTimeEpochSec;
    prevN = 0;
    curN = 1;
  }

  @VisibleForTesting
  void reset() {
    clear();

    startSec = -1;
    curN = -1;
    prevN = -1;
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

    if (curN != newCurN) {

      prevN = curN;
      curN = newCurN;
      if (log.isDebugEnabled()) {
        log.debug("New time points: prev: {}, current: {}", prevN, curN);
      }

      advanceTime();

    }
  }


  private int resolveInternalPriority(int n, OrderCategory category) {
    if (category == OrderCategory.DUMMY) {
      return -1;
    }

    if (n <= 0) {
      throw new IllegalArgumentException("Invalid current seconds: " + n);
    }

    return switch (n) {
      case 1, 2 -> INTERNAL_PRIORITIES[0][category.getIdx()];
      case 3 -> INTERNAL_PRIORITIES[1][category.getIdx()];
      case 4, 5, 6, 7, 8, 9 -> INTERNAL_PRIORITIES[2][category.getIdx()];
      case 10 -> INTERNAL_PRIORITIES[3][category.getIdx()];
      default -> INTERNAL_PRIORITIES[4][category.getIdx()];
    };

  }

  private void advanceTime() {

    if (prevN >= 11) {
      return;
    }

    int prevExpectedIntPNormal = resolveInternalPriority(prevN, OrderCategory.NORMAL);
    int curExpectedIntPNormal = resolveInternalPriority(curN, OrderCategory.NORMAL);

    int prevExpectedIntPPriority = resolveInternalPriority(prevN, OrderCategory.PRIORITY);
    int curExpectedIntPPriority = resolveInternalPriority(curN, OrderCategory.PRIORITY);

    if (prevExpectedIntPNormal == curExpectedIntPPriority &&
        prevExpectedIntPPriority == curExpectedIntPNormal && (
        curExpectedIntPNormal != curExpectedIntPPriority ||
            prevExpectedIntPNormal != prevExpectedIntPPriority)) {
      // flip, no collision
      tree.flipSubtrees(prevExpectedIntPPriority, prevExpectedIntPNormal);

      long prevExpectedIntPPriorityTime = sumEnqueueTime.getOrDefault(prevExpectedIntPPriority, 0L);
      long prevExpectedIntPNormalTime = sumEnqueueTime.getOrDefault(prevExpectedIntPNormal, 0L);

      // flip timings
      sumEnqueueTime.put(curExpectedIntPPriority, prevExpectedIntPNormalTime);
      sumEnqueueTime.put(curExpectedIntPNormal, prevExpectedIntPPriorityTime);

      if (log.isDebugEnabled()) {
        log.debug("Flipped normal internal priority: {} and priority internal priority: {}",
            prevExpectedIntPNormal, prevExpectedIntPPriority);
      }

    } else if (prevExpectedIntPPriority == prevExpectedIntPNormal &&
        curExpectedIntPNormal != curExpectedIntPPriority) {

      // unmerge - moving from prevN == 3 || prevN == 10
      Tree<QueueData, Integer> subTreePriority = new Tree<>();
      Tree<QueueData, Integer> subTreeNormal = new Tree<>();

      unmergeTrees(subTreePriority, subTreeNormal);

      tree.removeNoException(curExpectedIntPNormal);
      tree.removeNoException(curExpectedIntPPriority);

      tree.add(curExpectedIntPNormal, subTreeNormal);
      tree.add(curExpectedIntPPriority, subTreePriority);


      sumEnqueueTime.put(curExpectedIntPNormal,
          StreamSupport.stream(subTreeNormal.spliterator(), false)
              .mapToLong(e -> e.getKey().getEnqueueTimeSec()).sum());
      sumEnqueueTime.put(curExpectedIntPPriority,
          StreamSupport.stream(subTreePriority.spliterator(), false)
              .mapToLong(e -> e.getKey().getEnqueueTimeSec()).sum());


      if (log.isDebugEnabled()) {
        log.debug(
            "Unmerged trees from internal id: {} and added to normal internal id: {} (size: {}), "
                + "priority internal id: {} (size: {})",
            INTERNAL_PRIORITY2, curExpectedIntPNormal, subTreeNormal.size(),
            curExpectedIntPPriority, subTreePriority.size());
      }

    } else if (curExpectedIntPNormal == curExpectedIntPPriority &&
        prevExpectedIntPPriority != prevExpectedIntPNormal) {
      // merge - moving to curN == 3 || curN == 10
      Tree<QueueData, Integer> merged = mergeTrees(prevExpectedIntPPriority,
          prevExpectedIntPNormal);

      tree.remove(prevExpectedIntPPriority);
      tree.remove(prevExpectedIntPNormal);

      tree.add(curExpectedIntPNormal, merged);

      long prevExpectedIntPPriorityTime = sumEnqueueTime.getOrDefault(prevExpectedIntPPriority, 0L);
      long prevExpectedIntPNormalTime = sumEnqueueTime.getOrDefault(prevExpectedIntPNormal, 0L);

      sumEnqueueTime.remove(prevExpectedIntPPriority);
      sumEnqueueTime.remove(prevExpectedIntPNormal);

      sumEnqueueTime.put(curExpectedIntPNormal,
          prevExpectedIntPPriorityTime + prevExpectedIntPNormalTime);

      if (log.isDebugEnabled()) {
        log.debug("Merged trees from internal priority: {} and normal priority: {}",
            prevExpectedIntPPriority, prevExpectedIntPNormal);
      }

    } else if (curExpectedIntPNormal == curExpectedIntPPriority &&
        prevExpectedIntPPriority == prevExpectedIntPNormal) {

      // moving from prevN == 3 to prevN == 10 - nothing changed
      if (log.isDebugEnabled()) {
        if (log.isDebugEnabled()) {
          log.debug("No action is required - in merged state, prev priority: {}, cur priority: {}",
              prevExpectedIntPPriority, curExpectedIntPNormal);
        }
      }

    } else if (prevExpectedIntPNormal == curExpectedIntPNormal &&
        prevExpectedIntPPriority == curExpectedIntPPriority) {
      // no change in priorities
      // skip
    } else {
      throw new IllegalArgumentException();
    }
  }


  private void unmergeTrees(Tree<QueueData, Integer> priorityTree,
      Tree<QueueData, Integer> normalTree) {

    Entry<Integer, Tree<QueueData, Integer>> subTreeSource = tree.findByKey(INTERNAL_PRIORITY2);

    if (log.isDebugEnabled()) {
      log.debug("During unmerge the source tree of priority: {} is of size: {}",
          INTERNAL_PRIORITY2, subTreeSource != null ? subTreeSource.getSize() : "N/A");
    }

    if (subTreeSource == null) {
      return;
    }

    for (Entry<QueueData, Integer> entry : subTreeSource.getValue()) {
      if (entry.getKey().getOrderCategory() == OrderCategory.PRIORITY) {
        priorityTree.add(entry.getKey(), -1);
      } else if (entry.getKey().getOrderCategory() == OrderCategory.NORMAL) {
        normalTree.add(entry.getKey(), -1);
      } else {
        throw new IllegalArgumentException(
            "Invalid order category: " + entry.getKey().getOrderCategory());
      }
    }
  }

  private Tree<QueueData, Integer> mergeTrees(int priority1, int priority2) {
    return Util.mergeTwoEntries(tree, priority1, priority2);
  }


}
