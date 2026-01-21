package com.mcampo.cloudevents.stream;

import org.springframework.stereotype.Component;

import com.rabbitmq.stream.ByteCapacity;
import com.rabbitmq.stream.Consumer;
import com.rabbitmq.stream.Environment;
import com.rabbitmq.stream.OffsetSpecification;

public class Receiver {
    private final String name;

    public Receiver(String name) {
        this.name = name;
    }

    public void receive() {
        Environment environment = Environment.builder()
            .username("myuser")
            .password("secret")
            .build();

        String stream = "hello-java-stream";
        // so any part can be started first
        environment.streamCreator().stream(stream).maxLengthBytes(ByteCapacity.GB(5)).create();
        Consumer consumer = environment.consumerBuilder()
            .stream(stream)
            .offset(OffsetSpecification.next())
            .messageHandler((unused, message) -> {
                System.out.println("[" + name + "] Received message: " + new String(message.getBodyAsBinary()));
            }).build();
    }
}
