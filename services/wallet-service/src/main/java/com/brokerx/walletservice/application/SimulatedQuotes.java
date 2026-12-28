package com.brokerx.walletservice.application;

import com.brokerx.walletservice.domain.Instrument;
import com.brokerx.walletservice.ports.in.InstrumentService.QuotePoint;
import com.brokerx.walletservice.ports.in.dto.InstrumentDTO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.stream.LongStream;

/** Stateless demo feed. All replicas sample the same bounded series at a given UTC tick. */
final class SimulatedQuotes {
  static final int STEP_SECONDS = 5;
  static final int SAMPLES = 121;

  private SimulatedQuotes() {}

  static long tick(Instant now) {
    return Math.floorDiv(now.getEpochSecond(), STEP_SECONDS);
  }

  static BigDecimal price(Instrument asset, long tick) {
    long seed = asset.getSymbol().hashCode();
    double change = 0;
    // Interpolate independent waves so adjacent samples move together.
    for (int period : new int[] {1, 4, 16, 64}) {
      long i = Math.floorDiv(tick, period);
      double t = Math.floorMod(tick, period) / (double) period;
      double weight = Math.sqrt(period) / 15;
      change += weight * ((1 - t) * noise(seed, period, i) + t * noise(seed, period, i + 1));
    }
    BigDecimal step = asset.getTickSize();
    return asset
        .getPrice()
        .multiply(BigDecimal.valueOf(1 + 0.02 * change))
        .divide(step, 0, RoundingMode.HALF_UP)
        .max(BigDecimal.ONE)
        .multiply(step);
  }

  private static double noise(long seed, int period, long i) {
    return new java.util.SplittableRandom((seed << 32) ^ ((long) period << 24) ^ i)
        .nextDouble(-1, 1);
  }

  static InstrumentDTO quote(Instrument asset, long tick) {
    return new InstrumentDTO(
        asset.getSymbol(),
        asset.getName(),
        price(asset, tick),
        asset.getTickSize(),
        asset.getBandPercent(),
        asset.isActive(),
        asset.getCreatedAt());
  }

  static List<QuotePoint> history(Instrument asset, long end) {
    return LongStream.rangeClosed(end - SAMPLES + 1, end)
        .mapToObj(i -> new QuotePoint(Instant.ofEpochSecond(i * STEP_SECONDS), price(asset, i)))
        .toList();
  }
}
