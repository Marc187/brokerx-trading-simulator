package com.brokerx;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Test {

  @GetMapping("/hello")
  public String hello() {
    return "✅ BrokerX app is running!";
  }

  @GetMapping("/test")
  public String test() {
    return "✅ BrokerX app is running!";
  }
}
