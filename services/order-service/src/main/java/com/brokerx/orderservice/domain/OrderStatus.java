package com.brokerx.orderservice.domain;

public enum OrderStatus {
  NEW,
  REJECTED,
  WORKING,
  PARTIALLY_FILLED,
  FILLED,
  CANCELED
}
