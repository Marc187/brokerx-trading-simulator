package com.brokerx.matchingservice.adapters.in.web;

import com.brokerx.matchingservice.ports.in.MatchingService;
import com.brokerx.matchingservice.ports.in.dto.OrderDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/matching")
class MatchingController {

    private final MatchingService matchingService;

    MatchingController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @PostMapping({"", "/"})
    public void accept(@RequestBody OrderDTO order) {
        log.info("[MatchingController] Received request: POST /matching");
        log.info("[MatchingController] Accepting order id={} symbol={} side={} qty={}",
                order.id(), order.symbol(), order.side(), order.initialQuantity());

        matchingService.accept(order);
    }
}
