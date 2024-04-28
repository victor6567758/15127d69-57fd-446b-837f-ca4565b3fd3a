package com.alvaria.test.pqueue.service;

import com.alvaria.test.pqueue.model.QueueData;
import com.google.common.annotations.VisibleForTesting;
import java.util.List;

public interface GlobalPriorityQueueService {
  void enqueue(QueueData queueData);

  QueueData dequeue();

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
  long getSumEnqueueTimeSec();

  @VisibleForTesting
  int getTotalSize();


}
