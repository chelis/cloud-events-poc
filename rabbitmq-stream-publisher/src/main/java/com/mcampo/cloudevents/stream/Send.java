package com.mcampo.cloudevents.stream;

import com.rabbitmq.stream.*;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Send {
    
    @PostMapping("/send")
    public void send(@RequestBody String message) {
        Environment environment = Environment.builder()
            .username("myuser")
            .password("secret")
            .build();

        //The stream declaration operation is idempotent: the stream will only be created if it doesn't exist already.
        String stream = "hello-java-stream";
        environment.streamCreator().stream(stream).maxLengthBytes(ByteCapacity.GB(5)).create();
        Producer producer = environment.producerBuilder().stream(stream).build();
        producer.send(producer.messageBuilder().addData(message.getBytes()).build(), null);
        System.out.println(message + " message sent");
        // all connections are closed
        // could wait for receipt confirmation if wanted
    }
}
