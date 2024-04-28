package com.alvaria.test.pqueue.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@ToString
@EqualsAndHashCode(exclude = {"timeInQueueSec"})
public class QueueData implements Comparable<QueueData>{

  private final int enqueueTimeSec;
  private final long id;
  private final OrderCategory orderCategory;

  @Setter
  private int timeInQueueSec = -1;

  public QueueData(int enqueueTimeSec, long id) {
    this.enqueueTimeSec = enqueueTimeSec;
    this.id = id;
    orderCategory = getOrderCategory(id);
  }

  public double getPriority() {
    if (timeInQueueSec < 0) {
      throw new IllegalArgumentException("Invalid time in queue");
    }
    return QueueData.getPriority(orderCategory, timeInQueueSec);
  }

  public static double getPriority(OrderCategory orderCategory, long secsInQueue) {

    if (secsInQueue < 0) {
      throw new IllegalArgumentException("Invalid number of seconds for queued data");
    }

    return switch (orderCategory) {
      case VIP -> secsInQueue > 0 ? Math.max(4.0, 2.0 * secsInQueue * Math.log10(secsInQueue)) : 4.0;
      case NORMAL -> secsInQueue;
      case PRIORITY -> secsInQueue > 0 ? Math.max(3.0, secsInQueue * Math.log10(secsInQueue)) : 3.0;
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
