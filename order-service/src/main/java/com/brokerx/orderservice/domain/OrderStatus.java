package com.brokerx.orderservice.domain;


public enum OrderStatus {
    NEW,
    ACK,
    REJECTED,
    WORKING,
    PARTIALLY_FILLED,
    FILLED,
    CANCELED
}