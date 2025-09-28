package com.brokerx;

import com.brokerx.config.JwtProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
public class BrokerxApplication {

  public static void main(String[] args) {

    SpringApplication.run(BrokerxApplication.class, args);

  }

}
