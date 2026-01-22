package com.mcampo.cloudevents.springstream;

import com.rabbitmq.stream.*;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.rabbit.stream.producer.RabbitStreamTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import io.cloudevents.CloudEvent;
import io.cloudevents.core.builder.CloudEventBuilder;
import java.util.UUID;
import java.net.URI;
import java.time.OffsetDateTime;

@RestController
public class Send {
    @Autowired
    RabbitStreamTemplate template;

    @PostMapping("/send")
    public void send(@RequestBody String message) {
        // Convert the incoming string into a CloudEvent
        CloudEvent cloudEvent = CloudEventBuilder.v1()
            .withId(UUID.randomUUID().toString())
            .withType("com.mcampo.mcp.audit.toolcall")
            .withSource(URI.create("https://mcp-server/tools"))
            .withTime(OffsetDateTime.now())
            .withDataContentType("application/json")
            .withData(message.getBytes())
            // Optional: Add extensions for your audit metadata
            .withExtension("userid", "user123")
            .withExtension("toolname", "example-tool")
            .build();
        
        // Send the CloudEvent (not the plain message)
        template.convertAndSend(cloudEvent);
        
        System.out.println("CloudEvent sent - ID: " + cloudEvent.getId() + ", message: " + message);
    }
}
