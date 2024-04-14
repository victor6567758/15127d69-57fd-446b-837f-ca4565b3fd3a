package com.alvaria.test.pqueue.model;

import com.google.common.annotations.VisibleForTesting;
import lombok.Data;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class QueueData implements Comparable<QueueData>{

  private final int enqueueTimeSec;
  private final long id;
  private final OrderCategory orderCategory;

  public QueueData(int enqueueTimeSec, long id) {
    this.enqueueTimeSec = enqueueTimeSec;
    this.id = id;
    orderCategory = getOrderCategory(id);
  }

  @VisibleForTesting
  public static double getPriority(OrderCategory queueType, int secs) {

    if (secs < 0) {
      throw new IllegalArgumentException("Invalid number of seconds for queued data");
    }

    return switch (queueType) {
      case VIP -> secs > 0 ? Math.max(4.0, 2.0 * secs * Math.log(secs)) : 4.0;
      case NORMAL -> secs;
      case PRIORITY -> secs > 0 ? Math.max(3.0, secs * Math.log(secs)) : 3.0;
      case MANAGEMENT -> Double.MAX_VALUE;
      default -> throw new IllegalArgumentException("Queue type is invalid");
    };
  }

  private OrderCategory getOrderCategory(long id) {
    boolean div3 = id % 3 == 0;
    boolean div5 = id % 5 == 0;
    if (div3 && div5) {
      return OrderCategory.MANAGEMENT;
    } else if (div5) {
      return OrderCategory.VIP;
    } else if (div3) {
      return OrderCategory.PRIORITY;
    }
    return OrderCategory.NORMAL;
  }


  @Override
  public int compareTo(QueueData o) {
    int cmp = Integer.compare(enqueueTimeSec, o.enqueueTimeSec);
    if (cmp == 0) {
      cmp  = Long.compare(id, o.id);
    }
    return cmp;
  }
}
