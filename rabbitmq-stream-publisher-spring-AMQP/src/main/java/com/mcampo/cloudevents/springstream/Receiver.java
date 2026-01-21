package com.mcampo.cloudevents.springstream;

import org.springframework.stereotype.Component;
import org.springframework.amqp.rabbit.annotation.RabbitListener;


@Component
public class Receiver {

    @RabbitListener(queues = "stream.queue1", containerFactory = "rabbitListenerContainerFactory")
    public void listen(String message) {

        System.out.println("Received message: " + message);
    }
}
