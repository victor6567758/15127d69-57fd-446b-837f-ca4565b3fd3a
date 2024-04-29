package com.luxoft.test.pqueue.service;

import com.luxoft.test.pqueue.model.OrderCategory;
import com.luxoft.test.pqueue.model.QueueData;
import com.luxoft.test.pqueue.util.Util;
import com.google.common.annotations.VisibleForTesting;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Function;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.stream.Streams;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Primary
@Service
@Slf4j
public class GlobalPriorityQueueServiceImpl implements GlobalPriorityQueueService {

  private final Comparator<QueueData> comparator = Comparator.comparing(
          (Function<QueueData, Double>) o ->
              QueueData.getPriority(o.getOrderCategory(), o.getTimeInQueueSec())).reversed()
      .thenComparingLong(QueueData::getId);

  private final SortedSet<QueueData> ordered = new TreeSet<>(comparator);

  @Getter
  @SuppressWarnings("unchecked")
  private final LinkedHashMap<Long, QueueData>[] queues = new LinkedHashMap[]{
      new LinkedHashMap<>(),
      new LinkedHashMap<>(),
      new LinkedHashMap<>(),
      new LinkedHashMap<>()
  };


  @Getter
  private int startSec = -1;

  @Getter
  private int curSecondsSinceStart = -1;

  @Getter
  private int prevSecondsSinceStart = -1;

  private long sumEnqueueTimeSec;

  @Override
  public synchronized void enqueue(QueueData queueData) {
    proceedTime(queueData.getEnqueueTimeSec());

    if (queueData.getId() < 1) {
      throw new IllegalArgumentException("ID must be greater than 0");
    }

    queueData.setTimeInQueueSec(0);

    QueueData prev = queues[queueData.getOrderCategory().getIdx()].putIfAbsent(queueData.getId(),
        queueData);
    if (prev != null) {
      throw new IllegalArgumentException("Key with ID: " + queueData.getId() + " exists");
    }

    sumEnqueueTimeSec += queueData.getEnqueueTimeSec();
  }

  @Override
  public void recalculateTopWaitTimes(int curTimeEpochSec) {
    Arrays.stream(queues)
        .filter(entry -> !entry.isEmpty())
        .map(e -> e.lastEntry().getValue()).forEach( e -> {
          e.setTimeInQueueSec(curTimeEpochSec - e.getEnqueueTimeSec());
        });
  }

  @Override
  public synchronized QueueData dequeue(int curTimeEpochSec) {

    proceedTime(curTimeEpochSec);

    recalculateTopWaitTimes(curTimeEpochSec);

    // implicitly uses the previous current time
    QueueData queueData = Arrays.stream(queues)
        .filter(entry -> !entry.isEmpty())
        .map(e -> e.lastEntry().getValue())
        .max(Comparator.comparingDouble(QueueData::getPriority))
        .orElseThrow(() -> new IllegalArgumentException("No top"));

    sumEnqueueTimeSec -= queueData.getEnqueueTimeSec();

    // avoid rounding errors
    if (getTotalSize() == 0) {
      sumEnqueueTimeSec = 0;
    }

    return queues[queueData.getOrderCategory().getIdx()].remove(queueData.getId());

  }


  @Override
  public synchronized List<Long> getIdListSortedByPriority(int curTimeEpochSec) {

    // recalculate the priority list
    if (proceedTime(curTimeEpochSec)) {
      advanceTime(curTimeEpochSec);
    }

    return new ArrayList<>(ordered.stream().map(QueueData::getId).toList());
  }

  @Override
  public synchronized QueueData remove(long id) {
    for (Map<Long, QueueData> map : queues) {

      QueueData old = map.remove(id);
      if (old != null) {
        sumEnqueueTimeSec -= old.getEnqueueTimeSec();
        return old;
      }
    }

    throw new IllegalArgumentException("Cannot remove via id " + id);

  }


  @Override
  public synchronized int getPosition(long id, int curTimeEpochSec) {

    // recalculate the priority list
    if (proceedTime(curTimeEpochSec)) {
      advanceTime(curTimeEpochSec);
    }

    QueueData queueData = Streams.of(queues).map(e -> e.get(id))
        .filter(Objects::nonNull).findAny().orElseThrow(
            () -> new IllegalArgumentException("No  data for id: " + id));

    return ordered.headSet(queueData).size();
  }

  @Override
  public synchronized double getAverageWaitTime(int curTimeEpochSec) {
    int totalSize = getTotalSize();
    if (totalSize == 0) {
      return 0.0;
    }

    resolveCurTime(curTimeEpochSec);
    return ((double) curTimeEpochSec * totalSize - sumEnqueueTimeSec) / totalSize;
  }

  @Override
  public synchronized void clear() {
    sumEnqueueTimeSec = 0;
    ordered.clear();
    Arrays.stream(queues).forEach(LinkedHashMap::clear);
  }

  @Override
  public synchronized void initialize(int curTimeEpochSec) {
    if (curSecondsSinceStart != -1) {
      throw new IllegalArgumentException("Initialized to be called firstly");
    }
    startSec = curTimeEpochSec;
    prevSecondsSinceStart = -1;
    curSecondsSinceStart = 0;
  }

  @Override
  public synchronized void reset() {
    clear();

    startSec = -1;
    curSecondsSinceStart = -1;
    prevSecondsSinceStart = -1;
  }

  @VisibleForTesting
  public synchronized void debugQueueOutput() {
    log.debug("---- debug started ----");
    log.debug("prevSecondsSinceStart: {}, curSecondsSinceStart: {}",
        prevSecondsSinceStart, curSecondsSinceStart);


    for (QueueData entry : ordered) {
      log.debug("Queue entry: {}, current priority: {}", entry,
          QueueData.getPriority(entry.getOrderCategory(), entry.getTimeInQueueSec()));
    }

    log.debug("---- debug finished ----");
  }


  @Override
  public synchronized int getTotalSize() {
    return queues[OrderCategory.MANAGEMENT.getIdx()].size() +
        queues[OrderCategory.VIP.getIdx()].size() +
        queues[OrderCategory.NORMAL.getIdx()].size() +
        queues[OrderCategory.PRIORITY.getIdx()].size();
  }


  @Override
  public synchronized boolean proceedTime(int curTimeEpochSec) {
    int newCurSecondsSinceStart = resolveCurTime(curTimeEpochSec);

    if (curSecondsSinceStart != newCurSecondsSinceStart) {
      prevSecondsSinceStart = curSecondsSinceStart;
      curSecondsSinceStart = newCurSecondsSinceStart;
      if (log.isDebugEnabled()) {
        log.debug("New time points: prev: {}, current: {}", prevSecondsSinceStart,
            curSecondsSinceStart);
      }
      return true;
    }

    return false;
  }

  private void advanceTime(int curTimeEpochSec) {

    ordered.clear();

    Arrays.stream(queues)
        .filter(entry -> !entry.isEmpty())
        .map(e -> e.lastEntry().getValue())
        .forEach(e -> {
          e.setTimeInQueueSec(curTimeEpochSec - e.getEnqueueTimeSec());
          ordered.add(e);
        });

  }

  private int resolveCurTime(int curTimeEpochSec) {
    if (startSec == -1) {
      throw new IllegalArgumentException("Did you forget to call initialize(...)?");
    }

    if (curTimeEpochSec < startSec) {
      throw new IllegalArgumentException(String.format(
          "Request time: %s must not be less than start time: %s",
          Util.epochSecondToString(curTimeEpochSec),
          Util.epochSecondToString(startSec)));
    }

    int newCurSecondsSinceStart = curTimeEpochSec - startSec;
    if (newCurSecondsSinceStart == 0) {
      throw new IllegalArgumentException(
          "Time should start from the next second from initialization");
    }

    return newCurSecondsSinceStart;

  }

}
