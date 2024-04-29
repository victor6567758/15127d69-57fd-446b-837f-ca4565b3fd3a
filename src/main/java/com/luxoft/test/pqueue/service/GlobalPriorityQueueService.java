package com.luxoft.test.pqueue.service;

import com.luxoft.test.pqueue.model.QueueData;
import com.google.common.annotations.VisibleForTesting;
import java.util.LinkedHashMap;
import java.util.List;

public interface GlobalPriorityQueueService {
  void enqueue(QueueData queueData);

  QueueData dequeue(int curTimeEpochSec);

  List<Long> getIdListSortedByPriority(int curTimeEpochSec);

  QueueData remove(long id);

  int getPosition(long id, int curTimeEpochSec);

  double getAverageWaitTime(int curTimeEpochSec);

  void clear();

  void initialize(int curTimeEpochSec);

  @VisibleForTesting
  void reset();

  @VisibleForTesting
  int getStartSec();

  @VisibleForTesting
  int getCurSecondsSinceStart();

  @VisibleForTesting
  int getPrevSecondsSinceStart();

  @VisibleForTesting
  boolean proceedTime(int curTimeEpochSec);

  @VisibleForTesting
  void recalculateTopWaitTimes(int curTimeEpochSec);

  @VisibleForTesting
  int getTotalSize();

  @VisibleForTesting
  LinkedHashMap<Long, QueueData>[] getQueues();

}
