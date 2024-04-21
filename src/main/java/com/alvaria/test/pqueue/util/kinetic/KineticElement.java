package com.alvaria.test.pqueue.util.kinetic;

import java.util.function.Function;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public class KineticElement<E> {
  private final E element;
  private final Function<Double, Double> function;
}
