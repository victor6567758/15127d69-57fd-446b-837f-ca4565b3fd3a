package com.alvaria.test.pqueue.util.kinetic;

import java.util.Optional;

public class Certificate<E> {

  /**
   * Left element in certificate, has priority
   */
  public final E left;

  /**
   * Right element in certificate, does not have priority
   */
  public final E right;

  /**
   * When certficate expires. If not present, certificate is valid indefinitely
   */
  public final Optional<Double> expiryTime;

  public Certificate(final E left,
      final E right,
      final Double expiryTime) {
    this.left = left;
    this.right = right;
    this.expiryTime = Optional.of(expiryTime);
  }

  public Certificate(final E left,
      final E right) {
    this.left = left;
    this.right = right;
    this.expiryTime = Optional.empty();
  }
}
