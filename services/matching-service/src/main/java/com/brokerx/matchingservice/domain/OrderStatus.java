package com.brokerx.matchingservice.domain;

public enum OrderStatus {
  NEW,
  REJECTED,
  WORKING,
  PARTIALLY_FILLED,
  FILLED,
  CANCELED
}
