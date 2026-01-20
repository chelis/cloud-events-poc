package com.mcampo.cloud_events_poc.messagingrabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.listener.SimpleMessageListenerContainer;
import org.springframework.amqp.rabbit.listener.adapter.MessageListenerAdapter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class MessagingRabbitmqApplication {

  static final String blueExchangeName = "blue-exchange";
  static final String redExchangeName = "red-exchange";

  static final String queueBlue = "queue-blue";
  static final String queueRed= "queue-red";

  @Bean
  Queue queue() {
    return new Queue(queueBlue, false);
  }

  @Bean
  Queue queueRed() {
    return new Queue(queueRed, false);
  }

  @Bean
  TopicExchange exchange() {
    return new TopicExchange(blueExchangeName);
  }

  @Bean
  TopicExchange exchangeRed() {
    return new TopicExchange(redExchangeName);
  }

  @Bean
  Binding binding(@Qualifier("queue") Queue queue, @Qualifier("exchange") TopicExchange exchange) {
    System.out.println("Binding exchange: " + exchange.getName() + " queue: " + queue.getName());
    return BindingBuilder.bind(queue).to(exchange).with("blue.#");
  }

  @Bean
  Binding binding2(@Qualifier("queueRed") Queue queue, @Qualifier("exchangeRed") TopicExchange exchange) {
    System.out.println("Binding exchange: " + exchange.getName() + "queue: " + queue.getName());
    return BindingBuilder.bind(queue).to(exchange).with("red.#"); 
  }

  @Bean
  SimpleMessageListenerContainer containerBlue(ConnectionFactory connectionFactory,
      MessageListenerAdapter listenerAdapter) {
    SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();
    container.setConnectionFactory(connectionFactory);
    container.setQueueNames(queueBlue);
    container.setMessageListener(listenerAdapter);
    return container;
  }

  @Bean
  SimpleMessageListenerContainer containerRed(ConnectionFactory connectionFactory,
      MessageListenerAdapter listenerAdapter) {
    SimpleMessageListenerContainer container = new SimpleMessageListenerContainer();
    container.setConnectionFactory(connectionFactory);
    container.setQueueNames(queueRed);
    container.setMessageListener(listenerAdapter);
    return container;
  }

  @Bean
  MessageListenerAdapter listenerAdapter(Receiver receiver) {
    return new MessageListenerAdapter(receiver, "receiveMessage");
  }

  public static void main(String[] args) throws InterruptedException {
    SpringApplication.run(MessagingRabbitmqApplication.class, args).close();
  }

}