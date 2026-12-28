package com.brokerx.walletservice;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.brokerx.walletservice.application.InstrumentServiceAdapter;
import com.brokerx.walletservice.domain.Instrument;
import com.brokerx.walletservice.ports.out.InstrumentRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class QuoteHistoryTest {
  @Test
  void tenMinuteSeriesIsTickAlignedBoundedAndStableAcrossReads() {
    var repo = mock(InstrumentRepository.class);
    var asset =
        new Instrument(
            "ABC",
            "Demo",
            new BigDecimal("100"),
            new BigDecimal("0.05"),
            BigDecimal.TEN,
            true,
            Instant.EPOCH);
    when(repo.findBySymbol("ABC")).thenReturn(Optional.of(asset));
    var service = new InstrumentServiceAdapter(repo);
    var points = service.history("ABC");
    assertEquals(121, points.size());
    var repeated = service.history("ABC");
    assertTrue(points.stream().map(p -> p.price()).distinct().count() > 1);
    for (int i = 0; i < points.size(); i++) {
      var p = points.get(i);
      assertEquals(points.get(0).time().plusSeconds(5L * i), p.time());
      assertEquals(0, p.price().remainder(asset.getTickSize()).signum());
      assertTrue(p.price().subtract(asset.getPrice()).abs().doubleValue() <= 2.0);
      if (!p.time().isBefore(repeated.get(0).time())) assertTrue(repeated.contains(p));
    }
    assertEquals(new BigDecimal("100"), asset.getPrice());
  }
}
