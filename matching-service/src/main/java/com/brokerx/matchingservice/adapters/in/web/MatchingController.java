package com.brokerx.matchingservice.adapters.in.web;

import com.brokerx.matchingservice.ports.in.MatchingService;
import com.brokerx.matchingservice.ports.in.dto.OrderDTO;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mapping")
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