package com.brokerx.orderservice.adapters.in.web.forms;

import com.brokerx.orderservice.domain.OrderType;
import com.brokerx.orderservice.domain.Side;
import com.brokerx.orderservice.domain.TIF;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderForm {

  @NotNull private UUID clientOrderId;

  @NotBlank
  @Size(max = 16)
  private String symbol;

  @NotNull private Side side;

  @NotNull private OrderType type;

  @NotNull private TIF tif;

  @NotNull @Positive private int quantity;

  @Positive
  @Digits(integer = 16, fraction = 2)
  private BigDecimal limitPrice;

  @AssertTrue(message = "LIMIT orders require a price and MARKET orders must omit it.")
  public boolean isPriceCompatible() {
    return type == null || (type == OrderType.LIMIT) == (limitPrice != null);
  }

  @AssertTrue(message = "MARKET orders require IOC or FOK.")
  public boolean isTimeInForceCompatible() {
    return type != OrderType.MARKET || tif != TIF.DAY;
  }
}
