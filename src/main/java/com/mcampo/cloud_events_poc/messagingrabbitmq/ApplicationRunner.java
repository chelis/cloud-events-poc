package com.mcampo.cloud_events_poc.messagingrabbitmq;

import java.util.concurrent.TimeUnit;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ApplicationRunner implements CommandLineRunner {

  private final RabbitTemplate rabbitTemplate;
  private final Receiver receiver;

  public ApplicationRunner(Receiver receiver, RabbitTemplate rabbitTemplate) {
    this.receiver = receiver;
    this.rabbitTemplate = rabbitTemplate;
  }

  @Override
  public void run(String... args) throws Exception {
    System.out.println("Sending message 1...");
    rabbitTemplate.convertAndSend(MessagingRabbitmqApplication.blueExchangeName, "blue.baz", "Hello from Blue!");
    System.out.println("Sending message 2...");
    rabbitTemplate.convertAndSend(MessagingRabbitmqApplication.redExchangeName, "red.baz", "Hello from red!");
    receiver.getLatch().await(10000, TimeUnit.MILLISECONDS);
  }

}