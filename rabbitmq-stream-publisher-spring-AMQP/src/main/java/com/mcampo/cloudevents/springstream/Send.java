package com.mcampo.cloudevents.springstream;

import com.rabbitmq.stream.*;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.rabbit.stream.producer.RabbitStreamTemplate;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
public class Send {
    @Autowired
    RabbitStreamTemplate template;

    @PostMapping("/send")
    public void send(@RequestBody String message) {
        template.convertAndSend(message);
        
        System.out.println(message + " message sent");
        // all connections are closed
        // could wait for receipt confirmation if wanted
    }
}
