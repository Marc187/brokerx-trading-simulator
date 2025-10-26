package com.brokerx.matchingservice.adapters.in.web;

import com.brokerx.matchingservice.adapters.in.web.forms.AcceptedOrderCommand;
import com.brokerx.matchingservice.ports.in.MatchingService;
import com.brokerx.matchingservice.ports.in.dto.OrderDTO;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
class MatchingController {

    private final MatchingService matchingService;

    MatchingController(MatchingService matchingService) {
        this.matchingService = matchingService;
    }

    @PostMapping("/")
    public void accept(@RequestBody OrderDTO order) {
        matchingService.accept(order); // queues to symbol worker
    }
}