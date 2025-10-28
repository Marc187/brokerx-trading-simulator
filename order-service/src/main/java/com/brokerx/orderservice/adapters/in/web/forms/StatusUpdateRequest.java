package com.brokerx.orderservice.adapters.in.web.forms;

import com.brokerx.orderservice.domain.OrderStatus;

public record StatusUpdateRequest(OrderStatus status) {}
