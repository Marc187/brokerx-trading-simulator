package com.brokerx.orderservice;

import static org.junit.jupiter.api.Assertions.*;

import com.brokerx.orderservice.adapters.in.web.forms.OrderForm;
import com.brokerx.orderservice.domain.*;
import jakarta.validation.Validation;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrderFormTest {
  @ParameterizedTest
  @CsvSource({
    "LIMIT,DAY,,false",
    "MARKET,IOC,12.00,false",
    "MARKET,DAY,,false",
    "LIMIT,DAY,11.001,false",
    "LIMIT,DAY,10000000000000000,false",
    "LIMIT,DAY,10.00,true",
    "MARKET,IOC,,true",
    "MARKET,FOK,,true"
  })
  void validateBeforePersistence(OrderType type, TIF tif, String price, boolean valid) {
    var form = new OrderForm();
    form.setClientOrderId(UUID.randomUUID());
    form.setSymbol("AAPL");
    form.setSide(Side.BUY);
    form.setQuantity(1);
    form.setType(type);
    form.setTif(tif);
    if (price != null) form.setLimitPrice(new BigDecimal(price));
    try (var factory = Validation.buildDefaultValidatorFactory()) {
      assertEquals(valid, factory.getValidator().validate(form).isEmpty());
    }
  }
}
