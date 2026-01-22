package com.mcampo.cloudevents.springstream;

import io.cloudevents.CloudEvent;
import io.cloudevents.core.format.EventFormat;
import io.cloudevents.core.provider.EventFormatProvider;
import io.cloudevents.jackson.JsonFormat;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConversionException;
import org.springframework.amqp.support.converter.MessageConverter;

/**
 * Custom MessageConverter that handles CloudEvent serialization/deserialization
 * for RabbitMQ Streams using JSON format.
 */
public class CloudEventStreamMessageConverter implements MessageConverter {
    
    private final EventFormat eventFormat;
    
    public CloudEventStreamMessageConverter() {
        // Use JSON format for CloudEvents
        this.eventFormat = EventFormatProvider.getInstance().resolveFormat(JsonFormat.CONTENT_TYPE);
    }
    
    @Override
    public Message toMessage(Object object, MessageProperties messageProperties) throws MessageConversionException {
        if (!(object instanceof CloudEvent)) {
            throw new MessageConversionException("Object must be a CloudEvent");
        }
        
        try {
            CloudEvent cloudEvent = (CloudEvent) object;
            byte[] serialized = eventFormat.serialize(cloudEvent);
            
            // Set CloudEvents content type
            messageProperties.setContentType(JsonFormat.CONTENT_TYPE);
            
            // Add CloudEvents attributes as message headers for routing/filtering
            messageProperties.setHeader("ce_id", cloudEvent.getId());
            messageProperties.setHeader("ce_source", cloudEvent.getSource().toString());
            messageProperties.setHeader("ce_type", cloudEvent.getType());
            messageProperties.setHeader("ce_specversion", cloudEvent.getSpecVersion().toString());
            
            if (cloudEvent.getTime() != null) {
                messageProperties.setHeader("ce_time", cloudEvent.getTime().toString());
            }
            
            return new Message(serialized, messageProperties);
        } catch (Exception e) {
            throw new MessageConversionException("Failed to convert CloudEvent to Message", e);
        }
    }
    
    @Override
    public Object fromMessage(Message message) throws MessageConversionException {
        try {
            byte[] body = message.getBody();
            return eventFormat.deserialize(body);
        } catch (Exception e) {
            throw new MessageConversionException("Failed to convert Message to CloudEvent", e);
        }
    }
}
