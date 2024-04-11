package com.alvaria.test.pqueue.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum OrderCategory {
  DUMMY(-1),
  MANAGEMENT(0),
  PRIORITY(1),
  VIP(2),
  NORMAL(3);

  private final int idx;
}
