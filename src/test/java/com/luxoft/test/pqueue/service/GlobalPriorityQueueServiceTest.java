package com.luxoft.test.pqueue.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;
import static org.mockito.Mockito.doReturn;

import com.luxoft.test.pqueue.model.OrderCategory;
import com.luxoft.test.pqueue.model.QueueData;
import com.luxoft.test.pqueue.util.Util;
import java.util.Comparator;
import java.util.List;
import org.apache.commons.lang3.stream.Streams;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;


@SpringBootTest
@ActiveProfiles("test")
class GlobalPriorityQueueServiceTest {

  private static final int BULK_ODER_TEST = 100;

  @Autowired
  private GlobalPriorityQueueService service;


  private int epochStartSec;

  @BeforeEach
  public void setUp() {

    service.reset();
    epochStartSec = Util.getNowCurrentEpochSeconds();
    service.initialize(epochStartSec);
    assertThat(service.getStartSec()).isEqualTo(epochStartSec);
    assertThat(service.getCurSecondsSinceStart()).isEqualTo(0);
    assertThat(service.getPrevSecondsSinceStart()).isEqualTo(-1);
  }

  @Test
  public void advanceTimeTest() {

    Assertions.assertThrows(IllegalArgumentException.class, () -> {
      service.enqueue(new QueueData(epochStartSec, 1L));
    });

    service.enqueue(new QueueData(epochStartSec + 1, 1L));
    assertThat(service.getCurSecondsSinceStart()).isEqualTo(1);
    assertThat(service.getPrevSecondsSinceStart()).isEqualTo(0);

    service.enqueue(new QueueData(epochStartSec + 2, 2L));
    assertThat(service.getCurSecondsSinceStart()).isEqualTo(2);
    assertThat(service.getPrevSecondsSinceStart()).isEqualTo(1);

    service.enqueue(new QueueData(epochStartSec + 3, 3L));
    assertThat(service.getCurSecondsSinceStart()).isEqualTo(3);
    assertThat(service.getPrevSecondsSinceStart()).isEqualTo(2);

  }

  @Test
  void enqueueSameIdTest() {
    Assertions.assertThrows(IllegalArgumentException.class, () -> {
      service.enqueue(new QueueData(epochStartSec + 1, 1L));
      service.enqueue(new QueueData(epochStartSec + 2, 1L));
    });
  }

  @Test
  void dequeueEmptyTest() {
    Assertions.assertThrows(IllegalArgumentException.class, () -> {
      service.dequeue(epochStartSec + 3);
    });
  }

  @Test
  void enqueueDequeueInitialTimeTest() {

    QueueData priorityQueueData = new QueueData(epochStartSec + 1, 3);
    QueueData vipQueueData = new QueueData(epochStartSec + 1, 5);
    QueueData normalQueueData = new QueueData(epochStartSec + 1, 22);

    service.enqueue(normalQueueData);
    assertThat(normalQueueData.getTimeInQueueSec()).isZero();

    service.enqueue(vipQueueData);
    assertThat(vipQueueData.getTimeInQueueSec()).isZero();

    service.enqueue(priorityQueueData);
    assertThat(priorityQueueData.getTimeInQueueSec()).isZero();

    double priorityP = priorityQueueData.getPriority();
    assertThat(priorityP).isEqualTo(3);

    double vipP = vipQueueData.getPriority();
    assertThat(vipP).isEqualTo(4);

    double normalP = normalQueueData.getPriority();
    assertThat(normalP).isEqualTo(0);

    QueueData dataFirst = service.dequeue(epochStartSec + 1);
    assertThat(dataFirst).isEqualTo(vipQueueData);

    QueueData dataSecond = service.dequeue(epochStartSec + 1);
    assertThat(dataSecond).isEqualTo(priorityQueueData);

    QueueData dataLast = service.dequeue(epochStartSec + 1);
    assertThat(dataLast).isEqualTo(normalQueueData);

    Assertions.assertThrows(IllegalArgumentException.class, () -> {
      service.dequeue(epochStartSec + 1);
    });

  }

  @Test
  void enqueueDequeuePrioritiesChangedTest() {
    QueueData priorityQueueData = new QueueData(epochStartSec + 1, 3);
    QueueData vipQueueData = new QueueData(epochStartSec + 1, 5);
    QueueData normalQueueData = new QueueData(epochStartSec + 1, 22);

    service.enqueue(normalQueueData);
    assertThat(normalQueueData.getTimeInQueueSec()).isZero();
    assertThat(normalQueueData.getPriority()).isEqualTo(0);

    service.enqueue(vipQueueData);
    assertThat(vipQueueData.getTimeInQueueSec()).isZero();
    assertThat(vipQueueData.getPriority()).isEqualTo(4);

    service.enqueue(priorityQueueData);
    assertThat(priorityQueueData.getTimeInQueueSec()).isZero();
    assertThat(priorityQueueData.getPriority()).isEqualTo(3);

    service.proceedTime(epochStartSec + 5);
    int timePassed = service.getCurSecondsSinceStart() - service.getPrevSecondsSinceStart();
    assertThat(timePassed).isEqualTo(4);

    normalQueueData.setTimeInQueueSec(normalQueueData.getTimeInQueueSec() + timePassed);
    vipQueueData.setTimeInQueueSec(vipQueueData.getTimeInQueueSec() + timePassed);
    priorityQueueData.setTimeInQueueSec(priorityQueueData.getTimeInQueueSec() + timePassed);

    double normalPriority = normalQueueData.getPriority();
    double vipPriority = vipQueueData.getPriority();
    double priorityPriority = priorityQueueData.getPriority();

    assertThat(vipPriority).isGreaterThan(normalPriority);
    assertThat(normalPriority).isGreaterThan(priorityPriority);

    QueueData dataFirst = service.dequeue(epochStartSec + 5);
    assertThat(dataFirst).isEqualTo(vipQueueData);

    QueueData dataSecond = service.dequeue(epochStartSec + 5);
    assertThat(dataSecond).isEqualTo(normalQueueData);

    QueueData dataLast = service.dequeue(epochStartSec + 5);
    assertThat(dataLast).isEqualTo(priorityQueueData);

  }

  @Test
  void enqueueAndRemoveTest() {
    QueueData priorityQueueData = new QueueData(epochStartSec + 1, 3);
    QueueData vipQueueData = new QueueData(epochStartSec + 1, 5);
    QueueData normalQueueData = new QueueData(epochStartSec + 1, 22);

    service.enqueue(normalQueueData);
    assertThat(normalQueueData.getTimeInQueueSec()).isZero();
    assertThat(normalQueueData.getPriority()).isEqualTo(0);

    service.enqueue(vipQueueData);
    assertThat(vipQueueData.getTimeInQueueSec()).isZero();
    assertThat(vipQueueData.getPriority()).isEqualTo(4);

    service.enqueue(priorityQueueData);
    assertThat(priorityQueueData.getTimeInQueueSec()).isZero();
    assertThat(priorityQueueData.getPriority()).isEqualTo(3);

    QueueData old = service.remove(vipQueueData.getId());
    assertThat(old).isEqualTo(vipQueueData);

    QueueData dataFirst = service.dequeue(epochStartSec + 1);
    assertThat(dataFirst).isEqualTo(priorityQueueData);

    QueueData dataSecond = service.dequeue(epochStartSec + 1);
    assertThat(dataSecond).isEqualTo(normalQueueData);

    Assertions.assertThrows(IllegalArgumentException.class, () -> {
      service.dequeue(epochStartSec + 1);
    });
  }

  @Test
  void correctTimeInQueueOnDequeueTest() {
    QueueData priorityQueueData = new QueueData(epochStartSec + 1, 3);
    QueueData vipQueueData = new QueueData(epochStartSec + 2, 5);
    QueueData normalQueueData = new QueueData(epochStartSec + 3, 22);

    service.enqueue(normalQueueData);
    service.enqueue(vipQueueData);
    service.enqueue(priorityQueueData);

    service.recalculateTopWaitTimes(epochStartSec + 5);
    int normalWaitTime = service.getQueues()[OrderCategory.NORMAL.getIdx()].lastEntry().getValue().getTimeInQueueSec();
    int priorityWaitTime = service.getQueues()[OrderCategory.PRIORITY.getIdx()].lastEntry().getValue().getTimeInQueueSec();
    int vipWaitTime = service.getQueues()[OrderCategory.VIP.getIdx()].lastEntry().getValue().getTimeInQueueSec();
    assertThat(normalWaitTime).isEqualTo(5 - 3);
    assertThat(priorityWaitTime).isEqualTo(5 - 1);
    assertThat(vipWaitTime).isEqualTo(5 - 2);


    service.recalculateTopWaitTimes(epochStartSec + 6);
    normalWaitTime = service.getQueues()[OrderCategory.NORMAL.getIdx()].lastEntry().getValue().getTimeInQueueSec();
    priorityWaitTime = service.getQueues()[OrderCategory.PRIORITY.getIdx()].lastEntry().getValue().getTimeInQueueSec();
    vipWaitTime = service.getQueues()[OrderCategory.VIP.getIdx()].lastEntry().getValue().getTimeInQueueSec();

    assertThat(normalWaitTime).isEqualTo(6 - 3);
    assertThat(priorityWaitTime).isEqualTo(6 - 1);
    assertThat(vipWaitTime).isEqualTo(6 - 2);


    service.recalculateTopWaitTimes(epochStartSec + 7);
    normalWaitTime = service.getQueues()[OrderCategory.NORMAL.getIdx()].lastEntry().getValue().getTimeInQueueSec();
    priorityWaitTime = service.getQueues()[OrderCategory.PRIORITY.getIdx()].lastEntry().getValue().getTimeInQueueSec();
    vipWaitTime = service.getQueues()[OrderCategory.VIP.getIdx()].lastEntry().getValue().getTimeInQueueSec();

    assertThat(normalWaitTime).isEqualTo(7 - 3);
    assertThat(priorityWaitTime).isEqualTo(7 - 1);
    assertThat(vipWaitTime).isEqualTo(7 - 2);

  }

  @Test
  void getAverageWaitTimeTest() {
    QueueData priorityQueueData = new QueueData(epochStartSec + 1, 3);
    QueueData vipQueueData = new QueueData(epochStartSec + 2, 5);
    QueueData normalQueueData = new QueueData(epochStartSec + 3, 22);

    service.enqueue(normalQueueData);
    service.enqueue(vipQueueData);
    service.enqueue(priorityQueueData);

    normalQueueData.setTimeInQueueSec(normalQueueData.getTimeInQueueSec() + 2);
    vipQueueData.setTimeInQueueSec(vipQueueData.getTimeInQueueSec() + 1);
    priorityQueueData.setTimeInQueueSec(priorityQueueData.getTimeInQueueSec() + 0);

    double avrTimeExpected = (double)(normalQueueData.getTimeInQueueSec() + vipQueueData.getTimeInQueueSec() +
        priorityQueueData.getTimeInQueueSec() ) / service.getTotalSize();
    double avrTime = service.getAverageWaitTime(epochStartSec + 3);
    assertThat(avrTime).isCloseTo(avrTimeExpected, offset(0.01));
  }

  @Test
  void sortedByPriorityListSameTimeTest() {
    QueueData priorityQueueData = new QueueData(epochStartSec + 1, 3);
    QueueData vipQueueData = new QueueData(epochStartSec + 1, 5);
    QueueData normalQueueData = new QueueData(epochStartSec + 1, 22);

    service.enqueue(normalQueueData);
    service.enqueue(vipQueueData);
    service.enqueue(priorityQueueData);

    List<Long> ids = service.getIdListSortedByPriority(epochStartSec + 5);

    double priorityVip = vipQueueData.getPriority();
    double priorityNormal = normalQueueData.getPriority();
    double priorityPriority = priorityQueueData.getPriority();

    assertThat(priorityVip).isGreaterThan(priorityNormal);
    assertThat(priorityNormal).isGreaterThan(priorityPriority);

    // vip -> normal -> priority
    assertThat(ids.get(0)).isEqualTo(vipQueueData.getId());
    assertThat(ids.get(1)).isEqualTo(normalQueueData.getId());
    assertThat(ids.get(2)).isEqualTo(priorityQueueData.getId());

  }

  @Test
  void sortedByPriorityListDifferentTimeTest() {
    QueueData priorityQueueData = new QueueData(epochStartSec + 1, 3);
    QueueData vipQueueData = new QueueData(epochStartSec + 2, 5);
    QueueData normalQueueData = new QueueData(epochStartSec + 3, 22);

    service.enqueue(normalQueueData);
    service.enqueue(vipQueueData);
    service.enqueue(priorityQueueData);

    List<Long> ids = service.getIdListSortedByPriority(epochStartSec + 7);
    List<Long> idsExpected = Streams.of(vipQueueData, normalQueueData, priorityQueueData)
        .sorted(new Comparator<QueueData>() {
          @Override
          public int compare(QueueData o1, QueueData o2) {
            // reversed
            return Double.compare(o2.getPriority(), o1.getPriority());
          };
        }).map(QueueData::getId).toList();

    assertThat(ids).isEqualTo(idsExpected);

  }

  @Test
  void rankSameTimeTest() {
    QueueData priorityQueueData = new QueueData(epochStartSec + 1, 3);
    QueueData vipQueueData = new QueueData(epochStartSec + 1, 5);
    QueueData normalQueueData = new QueueData(epochStartSec + 1, 22);

    service.enqueue(normalQueueData);
    service.enqueue(vipQueueData);
    service.enqueue(priorityQueueData);

    List<Long> ids = service.getIdListSortedByPriority(epochStartSec + 5);

    // vip -> normal -> priority
    assertThat(service.getPosition(5, epochStartSec + 5)).isEqualTo(0);
    assertThat(service.getPosition(22, epochStartSec + 5)).isEqualTo(1);
    assertThat(service.getPosition(3, epochStartSec + 5)).isEqualTo(2);
  }

  @Test
  void rankDifferentTimeTest() {
    QueueData priorityQueueData = new QueueData(epochStartSec + 1, 3);
    QueueData vipQueueData = new QueueData(epochStartSec + 2, 5);
    QueueData normalQueueData = new QueueData(epochStartSec + 3, 22);

    service.enqueue(normalQueueData);
    service.enqueue(vipQueueData);
    service.enqueue(priorityQueueData);

    assertThat(service.getPosition(5, epochStartSec + 5)).isEqualTo(0);
    assertThat(service.getPosition(3, epochStartSec + 5)).isEqualTo(1);
    assertThat(service.getPosition(22, epochStartSec + 5)).isEqualTo(2);
  }




  @Test
  void clearVanillaTest() {
    service.enqueue(new QueueData(epochStartSec + 1, 1L));
    service.enqueue(new QueueData(epochStartSec + 3, 12L));

    assertThat(service.getIdListSortedByPriority(epochStartSec + 5)).isNotEmpty();
    service.clear();
    assertThat(service.getIdListSortedByPriority(epochStartSec + 5)).isEmpty();

  }

  @Test
  void enqueueInvalidIdTest() {

    Assertions.assertThrows(IllegalArgumentException.class, () -> {
      service.enqueue(new QueueData(Util.getNowCurrentEpochSeconds(), 0L));
    });
  }

  @Test
  void enqueueInvalidTimeTest() {

    Assertions.assertThrows(IllegalArgumentException.class, () -> {
      service.enqueue(new QueueData(Util.getNowCurrentEpochSeconds() - 10000000, 0L));
    });
  }

  @Test
  void enqueueRepeatedIdTest() {
    Assertions.assertThrows(IllegalArgumentException.class, () -> {
      service.enqueue(new QueueData(Util.getNowCurrentEpochSeconds() + 1, 1L));
      service.enqueue(new QueueData(Util.getNowCurrentEpochSeconds() + 2, 1L));
    });
  }

}