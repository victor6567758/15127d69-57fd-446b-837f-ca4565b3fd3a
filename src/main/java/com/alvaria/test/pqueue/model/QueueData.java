package com.alvaria.test.pqueue.model;

import lombok.Data;

@Data
public class QueueData implements Comparable<QueueData>{

  private final int enqueueTimeSec;
  private final long id;

  public static double getPriority(OrderCategory queueType, int secs) {

    if (secs < 0) {
      throw new IllegalArgumentException("Invalid number of seconds for queued data");
    }

    switch (queueType) {
      case VIP:
        return secs > 0 ? Math.max(4.0, 2.0 * secs * Math.log(secs)) : 4.0;
      case NORMAL:
        return secs;
      case PRIORITY:
        return secs > 0 ? Math.max(3.0, secs * Math.log(secs)) : 3.0;
      case MANAGEMENT:
        return Double.MAX_VALUE;
      default:
        throw new IllegalArgumentException("Queue type is invalid");
    }
  }

  public static OrderCategory getOrderCategory(QueueData queueData) {
    boolean div3 = queueData.getId() % 3 == 0;
    boolean div5 = queueData.getId() % 5 == 0;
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
    if (cmp != 0) {
      cmp  = Long.compare(id, o.id);
    }

    return cmp;

  }
}
