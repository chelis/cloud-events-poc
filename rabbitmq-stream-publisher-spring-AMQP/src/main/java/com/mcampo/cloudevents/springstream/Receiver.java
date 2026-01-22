package com.mcampo.cloudevents.springstream;

import org.springframework.stereotype.Component;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import io.cloudevents.CloudEvent;
import io.cloudevents.core.format.EventFormat;
import io.cloudevents.core.provider.EventFormatProvider;
import io.cloudevents.jackson.JsonFormat;

@Component
public class Receiver {
    
    private final EventFormat eventFormat;
    
    public Receiver() {
        this.eventFormat = EventFormatProvider.getInstance().resolveFormat(JsonFormat.CONTENT_TYPE);
    }

    @RabbitListener(queues = "stream.queue1", containerFactory = "rabbitListenerContainerFactory")
    public void listen(byte[] message) {
        try {
            // Manually deserialize the CloudEvent from bytes
            CloudEvent cloudEvent = eventFormat.deserialize(message);
            
            System.out.println("Received CloudEvent:");
            System.out.println("  ID: " + cloudEvent.getId());
            System.out.println("  Type: " + cloudEvent.getType());
            System.out.println("  Source: " + cloudEvent.getSource());
            System.out.println("  Time: " + cloudEvent.getTime());
            System.out.println("  Data: " + new String(cloudEvent.getData().toBytes()));
            
            Object userId = cloudEvent.getExtension("userid");
            Object toolName = cloudEvent.getExtension("toolname");
            System.out.println("  User ID: " + userId);
            System.out.println("  Tool Name: " + toolName);
        } catch (Exception e) {
            System.err.println("Failed to deserialize CloudEvent: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
