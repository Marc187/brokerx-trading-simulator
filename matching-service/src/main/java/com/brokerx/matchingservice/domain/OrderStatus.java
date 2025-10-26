package com.brokerx.matchingservice.domain;


public enum OrderStatus {
    NEW,
    ACK,
    REJECTED,
    WORKING,
    PARTIALLY_FILLED,
    FILLED,
    CANCELED
}