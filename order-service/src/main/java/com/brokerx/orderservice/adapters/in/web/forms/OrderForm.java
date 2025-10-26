package com.brokerx.orderservice.adapters.in.web.forms;

import com.brokerx.orderservice.domain.Side;
import com.brokerx.orderservice.domain.OrderType;
import com.brokerx.orderservice.domain.TIF;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.UUID;

@Getter
@Setter
public class OrderForm {

    @NotNull
    private UUID clientOrderId;

    @NotBlank
    private String symbol;

    @NotNull
    private Side side;

    @NotNull
    private OrderType type;

    @NotNull
    private TIF tif;

    @NotNull
    @Positive
    private int quantity;

    @Positive
    private BigDecimal limitPrice;

}
