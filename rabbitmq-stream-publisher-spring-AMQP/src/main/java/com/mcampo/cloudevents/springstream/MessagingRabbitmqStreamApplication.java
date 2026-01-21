package com.mcampo.cloudevents.springstream;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MessagingRabbitmqStreamApplication {

  public static void main(String[] args) throws InterruptedException {
    SpringApplication.run(MessagingRabbitmqStreamApplication.class, args);
  }

}
