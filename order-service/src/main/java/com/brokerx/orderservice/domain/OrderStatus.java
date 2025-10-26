package com.brokerx.orderservice.domain;


public enum OrderStatus {
    NEW,
    ACK,
    REJECTED,
    WORKING,
    FILLED,
    CANCELED
}