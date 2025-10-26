package com.brokerx.orderservice.adapters.out;

import com.brokerx.orderservice.domain.OrderType;
import com.brokerx.orderservice.domain.Side;
import com.brokerx.orderservice.ports.in.PreTradeChecks;
import com.brokerx.orderservice.ports.in.dto.InstrumentDTO;
import com.brokerx.orderservice.ports.in.dto.OrderCommand;
import com.brokerx.orderservice.ports.in.dto.PositionDTO;
import com.brokerx.orderservice.ports.out.WalletServicePort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;

@Component
public class PreTradeChecksAdapter implements PreTradeChecks {

    private final WalletServicePort walletService;

    public PreTradeChecksAdapter(WalletServicePort walletService) {
        this.walletService = walletService;
    }

    public void assertValid(OrderCommand orderCommand) {
        if (orderCommand.quantity() <= 0) fail("Quantity must be greater than zero.");

        InstrumentDTO instrument;
        try {
            instrument = walletService.getInstrumentBySymbol(orderCommand.symbol());
        } catch (WebClientResponseException e) {
            fail("Instrument service error.");
            return;
        }

        if (orderCommand.orderType() == OrderType.LIMIT) {
            if (orderCommand.limitPrice() == null) fail("Limit price is required.");
            if (!tickOk(orderCommand.limitPrice(), instrument.tickSize())) fail("Limit price must match tick size.");

            BigDecimal basePrice = instrument.price();
            BigDecimal bandPercentage = instrument.bandPercent().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);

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
            BigDecimal price = (orderCommand.orderType() == OrderType.LIMIT) ? orderCommand.limitPrice() : instrument.price();
            BigDecimal total = price.multiply(BigDecimal.valueOf(orderCommand.quantity()));

            BigDecimal balance;
            try {
                balance = walletService.getBalance(orderCommand.accountId());
            } catch (WebClientResponseException e) {
                fail("Wallet service error.");
                return;
            }

            if (balance.compareTo(total) < 0) fail("Insufficient funds.");
        } else {
            PositionDTO position;
            try {
                position = walletService.getPosition(orderCommand.accountId(),  orderCommand.symbol());
            } catch (WebClientResponseException e) {
                if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                    fail("Not enough shares to sell.");
                    return;
                }

                fail("Position service error.");
                return;
            }

            if (!(position.quantity().compareTo(BigInteger.valueOf(orderCommand.quantity())) >= 0)) fail("Not enough shares to sell. Current Shares for " + orderCommand.symbol() + ": " + position.quantity());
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