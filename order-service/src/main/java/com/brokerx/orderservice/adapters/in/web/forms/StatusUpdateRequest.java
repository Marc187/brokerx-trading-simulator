package com.brokerx.orderservice.adapters.in.web.forms;


import com.brokerx.orderservice.domain.OrderStatus;

import java.time.Instant;

public record StatusUpdateRequest(
        OrderStatus status
) {}