package com.brokerx.orderservice.adapters.out;

import com.brokerx.orderservice.domain.Instrument;
import com.brokerx.orderservice.domain.OrderType;
import com.brokerx.orderservice.domain.Side;
import com.brokerx.orderservice.ports.in.PreTradeChecks;
import com.brokerx.orderservice.ports.in.dto.OrderCommand;
import com.brokerx.orderservice.ports.out.InstrumentRepository;
import com.brokerx.orderservice.ports.out.WalletServicePort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PreTradeChecksAdapter implements PreTradeChecks {

    private final InstrumentRepository instrumentRepository;
    private final WalletServicePort walletService;

    public PreTradeChecksAdapter(InstrumentRepository instrumentRepository, WalletServicePort walletService) {
        this.instrumentRepository = instrumentRepository;
        this.walletService = walletService;
    }

    public void assertValid(OrderCommand orderCommand) {
        if (orderCommand.quantity() <= 0) fail("Quantity must be greater than zero.");

        Instrument instrument = instrumentRepository.findBySymbol(orderCommand.symbol())
                .orElseThrow(() -> new IllegalArgumentException("Instrument not found: " + orderCommand.symbol()));

        if (orderCommand.orderType() == OrderType.LIMIT) {
            if (orderCommand.limitPrice() == null) fail("Limit price is required.");
            if (!tickOk(orderCommand.limitPrice(), instrument.getTickSize())) fail("Limit price must match tick size.");

            BigDecimal basePrice = instrument.getPrice();
            BigDecimal bandPercentage = instrument.getBandPercent().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

            BigDecimal minPrice = basePrice.subtract(basePrice.multiply(bandPercentage));
            BigDecimal maxPrice = basePrice.add(basePrice.multiply(bandPercentage));

            if (orderCommand.limitPrice().compareTo(minPrice) < 0 ||
                    orderCommand.limitPrice().compareTo(maxPrice) > 0) {
                fail("Limit price must be within price band.");
            }
        } else {
            if (orderCommand.limitPrice() != null) fail("Price not allowed for MARKET orders.");
        }

        if (orderCommand.side() == Side.BUY) {
            BigDecimal price = (orderCommand.orderType() == OrderType.LIMIT) ? orderCommand.limitPrice() : instrument.getPrice();
            BigDecimal total = price.multiply(BigDecimal.valueOf(orderCommand.quantity()));

            if (walletService.getBalance(orderCommand.accountId()).compareTo(total) < 0) fail("Insufficient funds.");
        } else {
            if (!positionQ.canSell(orderCommand.accountId(), orderCommand.symbol(), orderCommand.quantity())) fail("SHORT_SELL_FORBIDDEN");
        }
    }

    private boolean tickOk(BigDecimal p, BigDecimal tick) {
        var units = p.divide(tick, 8, RoundingMode.HALF_UP);
        return units.stripTrailingZeros().scale() == 0;
    }

    private static void fail(String code) { throw new PreTradeException(code); }

    public static class PreTradeException extends RuntimeException {

        public PreTradeException(String message) {
            super(message);
        }

        public PreTradeException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}