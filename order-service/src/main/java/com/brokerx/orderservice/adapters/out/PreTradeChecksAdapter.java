package com.brokerx.orderservice.adapters.out;

import com.brokerx.orderservice.domain.OrderType;
import com.brokerx.orderservice.domain.Side;
import com.brokerx.orderservice.ports.in.PreTradeChecks;
import com.brokerx.orderservice.ports.in.dto.OrderCommand;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PreTradeChecksAdapter implements PreTradeChecks {
//    private final InstrumentQuery instrumentQ;
//    private final RiskLimits limits;
//    private final WalletQuery walletQ;
//    private final PositionQuery positionQ;
//    private final ReferencePriceService refPx;

    public void assertValid(OrderCommand orderCommand) {
//        if (orderCommand.quantity() == null || orderCommand.quantity() <= 0) fail("QTY_INVALID");
//        var instrument = instrumentQ.mustGet(orderCommand.symbol());
//
//        if (orderCommand.orderType() == OrderType.LIMIT) {
//            if (orderCommand.limitPrice() == null) fail("PRICE_REQUIRED");
//            if (!tickOk(orderCommand.limitPrice(), instrument.tickSize())) fail("TICK");
//            if (orderCommand.limitPrice().compareTo(instrument.minPrice()) < 0 || orderCommand.limitPrice().compareTo(instrument.maxPrice()) > 0) fail("PRICE_BAND");
//        } else {
//            if (orderCommand.limitPrice() != null) fail("PRICE_NOT_ALLOWED");
//        }
//
//        if (orderCommand.quantity() > limits.maxQtyPerOrder(orderCommand.accountId())) fail("USER_LIMIT");
//
//        if (orderCommand.side() == Side.BUY) {
//            var px = (orderCommand.type() == OrderType.LIMIT) ? orderCommand.limitPrice() : refPx.last(orderCommand.symbol());
//            var notional = px.multiply(BigDecimal.valueOf(orderCommand.quantity()));
//            if (walletQ.available(orderCommand.accountId()).compareTo(notional) < 0) fail("INSUFFICIENT_FUNDS");
//        } else {
//            if (!positionQ.canSell(orderCommand.accountId(), orderCommand.symbol(), orderCommand.quantity())) fail("SHORT_SELL_FORBIDDEN");
//        }
    }

    private boolean tickOk(BigDecimal p, BigDecimal tick) {
        var units = p.divide(tick, 8, RoundingMode.HALF_UP);
        return units.stripTrailingZeros().scale() == 0;
    }

//    private static void fail(String code) { throw new PreTradeException(code); }
}