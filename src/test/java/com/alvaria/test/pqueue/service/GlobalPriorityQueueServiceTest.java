package com.alvaria.test.pqueue.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doReturn;

import com.alvaria.test.pqueue.model.QueueData;
import com.alvaria.test.pqueue.util.Util;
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
  private GlobalPriorityQueueService queueService;

  private int epochStartSec;

  @BeforeEach
  public void setUp() {
    GlobalPriorityQueueServiceImpl serviceImpl = (GlobalPriorityQueueServiceImpl)queueService;

    serviceImpl.reset();
    epochStartSec = Util.getNowCurrentEpochSeconds();
    queueService.initialize(epochStartSec);
    assertThat(serviceImpl.getStartSec()).isEqualTo(epochStartSec);
    assertThat(serviceImpl.getCurSeconds()).isEqualTo(0);
    assertThat(serviceImpl.getPrevSeconds()).isEqualTo(-1);
  }

  @Test
  public void timeInQueueTimeTest() {
    QueueData queueData1 = new QueueData(epochStartSec + 1, 1L);
    queueService.enqueue(queueData1);
    assertThat(queueData1.getTimeInQueueSec()).isEqualTo(1);

    QueueData queueData2 = new QueueData(epochStartSec + 2, 1L);
    queueService.enqueue(queueData2);
    assertThat(queueData2.getTimeInQueueSec()).isEqualTo(2);

    QueueData queueData3 = new QueueData(epochStartSec + 3, 1L);
    queueService.enqueue(queueData3);
    assertThat(queueData3.getTimeInQueueSec()).isEqualTo(3);
  }

  @Test
  public void advanceTimeTest() {
    GlobalPriorityQueueServiceImpl serviceImpl = (GlobalPriorityQueueServiceImpl)queueService;

    Assertions.assertThrows(IllegalArgumentException.class, () -> {
      queueService.enqueue(new QueueData(epochStartSec, 1L));
    });

    queueService.enqueue(new QueueData(epochStartSec + 1, 1L));
    assertThat(serviceImpl.getCurSeconds()).isEqualTo(1);
    assertThat(serviceImpl.getPrevSeconds()).isEqualTo(0);

    queueService.enqueue(new QueueData(epochStartSec + 2, 2L));
    assertThat(serviceImpl.getCurSeconds()).isEqualTo(2);
    assertThat(serviceImpl.getPrevSeconds()).isEqualTo(1);

    queueService.enqueue(new QueueData(epochStartSec + 3, 3L));
    assertThat(serviceImpl.getCurSeconds()).isEqualTo(3);
    assertThat(serviceImpl.getPrevSeconds()).isEqualTo(2);

  }

//
//  @Test
//  void enqueueVanillaTest() {
//    int epochStartSec = Util.getNowCurrentEpochSeconds();
//    queueService.initialize(epochStartSec);
//    int testTime = epochStartSec + 3;
//
//    queueService.enqueue(new QueueData(epochStartSec + 1, 1L));
//    queueService.enqueue(new QueueData(epochStartSec + 3, 12L));
//
//    assertThat(queueService.getIdListSortedByPriority(testTime)).isNotEmpty();
//  }
//
//  @Test
//  void clearVanillaTest() {
//    int epochStartSec = Util.getNowCurrentEpochSeconds();
//    queueService.initialize(epochStartSec);
//    int testTime = epochStartSec + 3;
//
//    queueService.enqueue(new QueueData(epochStartSec + 1, 1L));
//    queueService.enqueue(new QueueData(epochStartSec + 3, 12L));
//
//    assertThat(queueService.getIdListSortedByPriority(testTime)).isNotEmpty();
//
//    queueService.clear();
//    assertThat(queueService.getIdListSortedByPriority(testTime)).isEmpty();
//
//  }
//
//  @Test
//  void enqueueInvalidIdTest() {
//
//    Assertions.assertThrows(IllegalArgumentException.class, () -> {
//      queueService.enqueue(new QueueData(Util.getNowCurrentEpochSeconds(), 0L));
//    });
//  }
//
//  @Test
//  void enqueueInvalidTimeTest() {
//
//    int epochStartSec = Util.getNowCurrentEpochSeconds();
//    queueService.initialize(epochStartSec);
//
//    Assertions.assertThrows(IllegalArgumentException.class, () -> {
//      queueService.enqueue(new QueueData(epochStartSec, 0L));
//    });
//
//    Assertions.assertThrows(IllegalArgumentException.class, () -> {
//      queueService.enqueue(new QueueData(Util.getNowCurrentEpochSeconds() - 10000000, 0L));
//    });
//  }
//
//  @Test
//  void enqueueRepeatedIdTest() {
//    Assertions.assertThrows(IllegalArgumentException.class, () -> {
//      queueService.enqueue(new QueueData(Util.getNowCurrentEpochSeconds() + 1, 1L));
//      queueService.enqueue(new QueueData(Util.getNowCurrentEpochSeconds() + 2, 1L));
//    });
//  }
//
//  @Test
//  void enqueuePriorityCategoryAndGetIdsTest() {
//    int epochStartSec = Util.getNowCurrentEpochSeconds();
//    queueService.initialize(epochStartSec);
//    int testTime = epochStartSec + 30;
//
//    QueueData queueData1 = new QueueData(epochStartSec + 10, 3);
//    assertThat(queueData1.getOrderCategory()).isEqualTo(OrderCategory.PRIORITY);
//
//    QueueData queueData2 = new QueueData(epochStartSec + 20, 9);
//    assertThat(queueData2.getOrderCategory()).isEqualTo(OrderCategory.PRIORITY);
//
//    QueueData queueData3 = new QueueData(epochStartSec + 30, 12);
//    assertThat(queueData3.getOrderCategory()).isEqualTo(OrderCategory.PRIORITY);
//
//    //
//    Pair<QueueData, Double> pair1 = new ImmutablePair<>(queueData1,
//        QueueData.getPriority(OrderCategory.PRIORITY, testTime - epochStartSec));
//    Pair<QueueData, Double> pair2 = new ImmutablePair<>(queueData2,
//        QueueData.getPriority(OrderCategory.PRIORITY, testTime - epochStartSec));
//    Pair<QueueData, Double> pair3 = new ImmutablePair<>(queueData3,
//        QueueData.getPriority(OrderCategory.PRIORITY, testTime - epochStartSec));
//
//    List<Pair<QueueData, Double>> pairs = Stream.of(pair1, pair2, pair3)
//        .sorted((o1, o2) -> o2.getRight().compareTo(o1.getRight())).toList();
//
//    pairs.forEach(data -> queueService.enqueue(data.getLeft()));
//    List<Long> expected = pairs.stream().map(elem -> elem.getLeft().getId()).collect(Collectors.toList());
//
//    List<Long> result = queueService.getIdListSortedByPriority(testTime);
//    assertThat(result).isEqualTo(expected);
//  }
//
//  @Test
//  void enqueueNormalAndMangementSameTimeAndGetIdsTest() {
//    int epochStartSec = Util.getNowCurrentEpochSeconds();
//    queueService.initialize(epochStartSec);
//
//    QueueData queueData1 = new QueueData(epochStartSec + 1, 3 * 5);
//    assertThat(queueData1.getOrderCategory()).isEqualTo(OrderCategory.MANAGEMENT);
//    queueService.enqueue(queueData1);
//
//    QueueData queueData2 = new QueueData(epochStartSec + 1, 3 * 5 * 3);
//    assertThat(queueData2.getOrderCategory()).isEqualTo(OrderCategory.MANAGEMENT);
//    queueService.enqueue(queueData2);
//
//    QueueData queueData3 = new QueueData(epochStartSec + 1, 22);
//    assertThat(queueData3.getOrderCategory()).isEqualTo(OrderCategory.NORMAL);
//    queueService.enqueue(queueData3);
//
//    QueueData queueData4 = new QueueData(epochStartSec + 1, 23);
//    assertThat(queueData4.getOrderCategory()).isEqualTo(OrderCategory.NORMAL);
//    queueService.enqueue(queueData4);
//
//    List<Long> result = queueService.getIdListSortedByPriority(epochStartSec + 1);
//    assertThat(result.subList(0, 2)).containsExactlyInAnyOrder(3 * 5L, 3 * 5 * 3L);
//    assertThat(result.subList(2, 4)).containsExactlyInAnyOrder(22L, 23L);
//
//  }
//
//  @Test
//  void enqueueDifferentCategoriesAndListTest() {
//    int epochStartSec = Util.getNowCurrentEpochSeconds();
//    queueService.initialize(epochStartSec);
//    int testTime = epochStartSec + 40;
//
//    QueueData queueData1 = new QueueData(epochStartSec + 10, 3 * 5);
//    assertThat(queueData1.getOrderCategory()).isEqualTo(OrderCategory.MANAGEMENT);
//
//    QueueData queueData2 = new QueueData(epochStartSec + 20, 3);
//    assertThat(queueData2.getOrderCategory()).isEqualTo(OrderCategory.PRIORITY);
//
//    QueueData queueData3 = new QueueData(epochStartSec + 30, 5);
//    assertThat(queueData3.getOrderCategory()).isEqualTo(OrderCategory.VIP);
//
//    QueueData queueData4 = new QueueData(epochStartSec + 40, 22);
//    assertThat(queueData4.getOrderCategory()).isEqualTo(OrderCategory.NORMAL);
//
//    //
//    Pair<QueueData, Double> pair1 = new ImmutablePair<>(queueData1,
//        QueueData.getPriority(OrderCategory.MANAGEMENT, testTime - epochStartSec));
//    Pair<QueueData, Double> pair2 = new ImmutablePair<>(queueData2,
//        QueueData.getPriority(OrderCategory.PRIORITY, testTime - epochStartSec));
//    Pair<QueueData, Double> pair3 = new ImmutablePair<>(queueData3,
//        QueueData.getPriority(OrderCategory.VIP, testTime - epochStartSec));
//    Pair<QueueData, Double> pair4 = new ImmutablePair<>(queueData4,
//        QueueData.getPriority(OrderCategory.NORMAL, testTime - epochStartSec));
//
//
//    List<Pair<QueueData, Double>> pairs = Stream.of(pair1, pair2, pair3, pair4)
//        .sorted((o1, o2) -> o2.getRight().compareTo(o1.getRight())).toList();
//
//    pairs.forEach(data -> queueService.enqueue(data.getLeft()));
//    List<Long> expected = pairs.stream().map(elem -> elem.getLeft().getId()).collect(Collectors.toList());
//
//    List<Long> result = queueService.getIdListSortedByPriority(testTime);
//    assertThat(result).isEqualTo(expected);
//
//  }
//
//  @Test
//  void findPositionIdManagementCategoryDifferentPrioritiesTest() {
//    int epochStartSec = Util.getNowCurrentEpochSeconds();
//    queueService.initialize(epochStartSec);
//    int testTime = epochStartSec + 30;
//
//    QueueData queueData1 = new QueueData(epochStartSec + 10, 3 * 5);
//    assertThat(queueData1.getOrderCategory()).isEqualTo(OrderCategory.MANAGEMENT);
//    queueService.enqueue(queueData1);
//
//    QueueData queueData2 = new QueueData(epochStartSec + 20, 3 * 5 * 3);
//    assertThat(queueData2.getOrderCategory()).isEqualTo(OrderCategory.MANAGEMENT);
//    queueService.enqueue(queueData2);
//
//    QueueData queueData3 = new QueueData(epochStartSec + 30, 3 * 5 * 3 * 5);
//    assertThat(queueData3.getOrderCategory()).isEqualTo(OrderCategory.MANAGEMENT);
//    queueService.enqueue(queueData3);
//
//    List<Long> resultList = queueService.getIdListSortedByPriority(testTime);
//
//    assertThat(queueService.getPosition(queueData1.getId(), testTime))
//        .isEqualTo(0);
//    assertThat(queueService.getPosition(queueData2.getId(), testTime))
//        .isEqualTo(1);
//    assertThat(queueService.getPosition(queueData3.getId(), testTime))
//        .isEqualTo(2);
//
//    assertThat(resultList.get(0))
//        .isEqualTo(resultList.get(queueService.getPosition(queueData1.getId(), testTime)));
//    assertThat(resultList.get(1))
//        .isEqualTo(resultList.get(queueService.getPosition(queueData2.getId(), testTime)));
//    assertThat(resultList.get(2))
//        .isEqualTo(resultList.get(queueService.getPosition(queueData3.getId(), testTime)));
//
//  }
//
//  @Test
//  void findPositionIdNonManagementCategoriesDifferentPrioritiesTest() {
//    int epochStartSec = Util.getNowCurrentEpochSeconds();
//    queueService.initialize(epochStartSec);
//    int testTime = epochStartSec + 40;
//
//    QueueData queueData1 = new QueueData(epochStartSec + 10, 5);
//    assertThat(queueData1.getOrderCategory()).isEqualTo(OrderCategory.VIP);
//
//
//    QueueData queueData2 = new QueueData(epochStartSec + 20, 22);
//    assertThat(queueData2.getOrderCategory()).isEqualTo(OrderCategory.NORMAL);
//
//    QueueData queueData3 = new QueueData(epochStartSec + 30, 23);
//    assertThat(queueData3.getOrderCategory()).isEqualTo(OrderCategory.NORMAL);
//
//    QueueData queueData4 = new QueueData(epochStartSec + 40, 3);
//    assertThat(queueData4.getOrderCategory()).isEqualTo(OrderCategory.PRIORITY);
//
//    //
//    Pair<QueueData, Double> pair1 = new ImmutablePair<>(queueData1,
//        QueueData.getPriority(OrderCategory.VIP, testTime - epochStartSec));
//
//    Pair<QueueData, Double> pair2 = new ImmutablePair<>(queueData2,
//        QueueData.getPriority(OrderCategory.NORMAL, testTime - epochStartSec));
//
//    Pair<QueueData, Double> pair3 = new ImmutablePair<>(queueData3,
//        QueueData.getPriority(OrderCategory.NORMAL, testTime - epochStartSec));
//
//    Pair<QueueData, Double> pair4 = new ImmutablePair<>(queueData4,
//        QueueData.getPriority(OrderCategory.PRIORITY, testTime - epochStartSec));
//
//    //
//    List<Pair<QueueData, Double>> pairs = Stream.of(pair1, pair2, pair3, pair4)
//        .sorted((o1, o2) -> o2.getRight().compareTo(o1.getRight())).toList();
//
//    pairs.forEach(data -> queueService.enqueue(data.getLeft()));
//    List<Long> expected = pairs.stream().map(elem -> elem.getLeft().getId()).collect(Collectors.toList());
//
//    List<Long> result = queueService.getIdListSortedByPriority(testTime);
//    assertThat(result).isEqualTo(expected);
//
//    for (int i = 0; i < pairs.size() - 1; i++) {
//      assertThat(queueService.getPosition(pairs.get(i).getLeft().getId(), testTime)).isEqualTo(i);
//    }
//
//  }
//
//  @Test
//  void averageOverSingleCategoryTest() {
//    int epochStartSec = Util.getNowCurrentEpochSeconds();
//    queueService.initialize(epochStartSec);
//    int testTime = epochStartSec + 30;
//
//    QueueData queueData1 = new QueueData(epochStartSec + 10, 3);
//    assertThat(queueData1.getOrderCategory()).isEqualTo(OrderCategory.PRIORITY);
//
//    QueueData queueData2 = new QueueData(epochStartSec + 20, 9);
//    assertThat(queueData2.getOrderCategory()).isEqualTo(OrderCategory.PRIORITY);
//
//    QueueData queueData3 = new QueueData(epochStartSec + 30, 12);
//    assertThat(queueData3.getOrderCategory()).isEqualTo(OrderCategory.PRIORITY);
//
//    queueService.enqueue(queueData1);
//    queueService.enqueue(queueData2);
//    queueService.enqueue(queueData3);
//
//    // (90  - 10 - 20 - 30 ) / 3 = 30 / 3
//    double expectedAvrTime =
//        (3*testTime - ((epochStartSec + 10) + (epochStartSec + 20) + (epochStartSec + 30))) / 3.0;
//
//    double avrResult = queueService.getAverageWaitTime(testTime);
//    assertThat(expectedAvrTime).isCloseTo(avrResult, TestConst.TEST_DOUBLE_OFFSET);
//
//  }
//
//  @Test
//  void testAverageOverEmptyQueueTest() {
//    Assertions.assertThrows(IllegalArgumentException.class, () -> {
//      queueService.getAverageWaitTime(Util.getNowCurrentEpochSeconds());
//    });
//  }
//
//  @Test
//  void bulkRandomGeneratedOrdersDequeueTest() {
//    int testTime = enqueueBulkData();
//
//    double prevPriorityDequeued = -1.0;
//    for (int i = 0; i < BULK_ODER_TEST; i++) {
//      QueueData dequeuedData = queueService.dequeue(testTime);
//
//      int timeInQueue = testTime - dequeuedData.getEnqueueTimeSec();
//      double priorityDequeued = QueueData.getPriority(dequeuedData.getOrderCategory(),
//          testTime - dequeuedData.getEnqueueTimeSec());
//
////      if (prevPriorityDequeued > 0) {
////        assertThat(prevPriorityDequeued >= priorityDequeued).isTrue();
////      }
////
////      prevPriorityDequeued = priorityDequeued;
//    }
//  }
//
//  @Test
//  void bulkRandomGeneratedOrdersRemoveTest() {
//    int testTime = enqueueBulkData();
//    List<Long> idList = queueService.getIdListSortedByPriority(testTime);
//    assertThat(idList.size()).isEqualTo(BULK_ODER_TEST);
//
//    int[] iArr = new int[1];
//    Set<Long> removed = new HashSet<>();
//    for (int i = 0; i < idList.size(); i++) {
//      if (i % 2 == 0) {
//        queueService.remove(idList.get(i));
//        removed.add(idList.get(i));
//
//        iArr[0] = i;
//        Assertions.assertThrows(IllegalArgumentException.class, () -> {
//          queueService.getPosition(idList.get(iArr[0]), testTime);
//        }, "Index: " + iArr[0] + ", Order ID: " + iArr[0]);
//
//      }
//    }
//
//    List<Long> newIdList = queueService.getIdListSortedByPriority(testTime);
//    newIdList.forEach(orderId -> {
//      assertThat(removed).doesNotContain(orderId);
//    });
//  }
//
//  @Disabled
//  @Test
//  void bulkRandomGeneratedOrdersPositionCorrectTest() {
//    int testTime = enqueueBulkData();
//
//    List<Long> idList = queueService.getIdListSortedByPriority(testTime);
//    assertThat(idList.size()).isEqualTo(BULK_ODER_TEST);
//
//    for (int i = 0; i < idList.size(); i++) {
//      long topId = idList.get(i);
//      assertThat(queueService.getPosition(topId, testTime)).isEqualTo(i);
//    }
//  }
//
//  private int enqueueBulkData() {
//    int curEpochSec = Util.getNowCurrentEpochSeconds();
//    queueService.initialize(curEpochSec);
//
//    int beginInsertionTime = curEpochSec + (int) Duration.of(1, ChronoUnit.MINUTES).getSeconds();
//    int endInsertionTime = beginInsertionTime + (int) Duration.of(90, ChronoUnit.HOURS).getSeconds();
//    int testTime = endInsertionTime + (int) Duration.of(2, ChronoUnit.SECONDS).getSeconds();
//
//    ThreadLocalRandom random = ThreadLocalRandom.current();
//    Map<OrderCategory, Integer> categories = new HashMap<>();
//    for (int i = 0; i < BULK_ODER_TEST; i++) {
//
//      int insertTime = random.nextInt(endInsertionTime - beginInsertionTime) + beginInsertionTime;
//      QueueData queueData = new QueueData(insertTime, i + 1);
//
//      OrderCategory category = queueData.getOrderCategory();
//      categories.put(category, categories.getOrDefault(category, 0) + 1);
//
//      queueService.enqueue(queueData);
//    }
//    assertThat(categories.values().stream().mapToInt(value -> value).filter(value -> value == 0).count()).isZero();
//    return testTime;
//  }


}