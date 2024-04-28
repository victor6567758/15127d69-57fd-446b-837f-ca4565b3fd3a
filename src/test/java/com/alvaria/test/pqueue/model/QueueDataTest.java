package com.alvaria.test.pqueue.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.offset;

import org.junit.jupiter.api.Test;

class QueueDataTest {
  @Test
  void managementIdTest() {
    int id = 15;
    assertThat(id % 3 == 0 && id % 5 == 0).isTrue();
    assertThat(new QueueData(1000, 15).getOrderCategory()).isEqualTo(OrderCategory.MANAGEMENT);
  }

  @Test
  void vipIdTest() {
    int id = 5;
    assertThat(id % 3 != 0 && id % 5 == 0).isTrue();
    assertThat(new QueueData(1000, 5).getOrderCategory()).isEqualTo(OrderCategory.VIP);
  }

  @Test
  void priorityIdTest() {
    int id = 3;
    assertThat(id % 3 == 0 && id % 5 != 0).isTrue();
    assertThat(new QueueData(1000, 3).getOrderCategory()).isEqualTo(OrderCategory.PRIORITY);
  }

  @Test
  void normalIdTest() {
    int id = 22;
    assertThat(id % 3 != 0 && id % 5 != 0).isTrue();
    assertThat(new QueueData(1000, 22).getOrderCategory()).isEqualTo(OrderCategory.NORMAL);
  }

  @Test
  void getPriorityNormalCategoryZeroTimeTest() {
    assertThat(QueueData.getPriority(OrderCategory.NORMAL, 0)).isCloseTo(0, offset(0.01));
  }

  @Test
  void getPriorityManagementCategoryZeroTimeTest() {
    assertThat(QueueData.getPriority(OrderCategory.MANAGEMENT, 0)).isCloseTo(Double.MAX_VALUE, offset(0.01));
  }

  @Test
  void getPriorityPriorityCategoryZeroTimeTest() {
    assertThat(QueueData.getPriority(OrderCategory.PRIORITY, 0)).isCloseTo(3.0, offset(0.01));
  }

  @Test
  void getPriorityVipCategoryZeroTimeTest() {
    assertThat(QueueData.getPriority(OrderCategory.VIP, 0)).isCloseTo(4.0, offset(0.01));
  }

  @Test
  void getPriorityNormalCategoryTest() {
    assertThat(QueueData.getPriority(OrderCategory.NORMAL, 10)).isCloseTo(10, offset(0.01));
  }

  @Test
  void getPriorityManagementCategoryTest() {
    assertThat(QueueData.getPriority(OrderCategory.MANAGEMENT, 10)).isCloseTo(Double.MAX_VALUE, offset(0.01));
  }

  @Test
  void getPriorityPriorityCategoryTest() {
    assertThat(QueueData.getPriority(OrderCategory.PRIORITY, 10)).isCloseTo(10 * Math.log10(10), offset(0.01));
  }

  @Test
  void getPriorityVipCategoryTest() {
    assertThat(QueueData.getPriority(OrderCategory.VIP, 10)).isCloseTo(2.0 * 10 * Math.log10(10), offset(0.01));
  }

  @Test
  void comparableEqualTest() {
    QueueData qd1 = new QueueData(1000, 15);
    QueueData qd2 = new QueueData(1000, 15);
    assertThat(qd1.compareTo(qd2)).isEqualTo(0);
  }

  @Test
  void comparableNonEqualDifferentTimeTest() {
    QueueData qd1 = new QueueData(1000, 15);
    QueueData qd2 = new QueueData(2000, 15);
    assertThat(qd1.compareTo(qd2)).isEqualTo(-1);
  }

  @Test
  void comparableNonEqualDifferentIdTest() {
    QueueData qd1 = new QueueData(1000, 18);
    QueueData qd2 = new QueueData(1000, 15);
    assertThat(qd1.compareTo(qd2)).isEqualTo(1);
  }


}