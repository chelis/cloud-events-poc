package com.mcampo.cloudevents.springstream;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import com.rabbitmq.stream.Environment;
import java.time.Duration;
import org.springframework.rabbit.stream.producer.RabbitStreamTemplate;
import org.springframework.rabbit.stream.support.StreamAdmin;
import org.springframework.amqp.rabbit.listener.RabbitListenerContainerFactory;
import com.rabbitmq.stream.OffsetSpecification;
import org.springframework.rabbit.stream.listener.StreamListenerContainer;
import org.springframework.rabbit.stream.config.StreamRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;

@Configuration
@EnableRabbit  
public class AppConfiguration {

    @Bean
    public CloudEventStreamMessageConverter cloudEventMessageConverter() {
        return new CloudEventStreamMessageConverter();
    }

    @Bean
    RabbitListenerContainerFactory<StreamListenerContainer> rabbitListenerContainerFactory(
            Environment env, 
            CloudEventStreamMessageConverter messageConverter) {
        StreamRabbitListenerContainerFactory factory = new StreamRabbitListenerContainerFactory(env);
        factory.setConsumerCustomizer((id, builder) -> {
            builder.name("myConsumer")
                    .offset(OffsetSpecification.first())
                    .manualTrackingStrategy();
        });
        // Note: StreamRabbitListenerContainerFactory doesn't support custom message converters directly
        // The conversion happens in the listener method parameter binding
        return factory;
    }

    // it is unclear how to setup this and not in the spring documentation. When using the client directly one is instantiated in each send/read
    @Bean
    public Environment rabbitmqStreamEnvironment() {
        return Environment.builder()
            .username("myuser")
            .password("secret")
            .build();
    }

    
    @Bean
    public StreamAdmin streamAdmin(Environment env) {
        return new StreamAdmin(env, streamCreator -> {
            streamCreator.stream("stream.queue1").maxAge(Duration.ofHours(2)).create();
            streamCreator.stream("stream.queue2").create();
        });
    
    }

    @Bean
    public RabbitStreamTemplate rabbitStreamTemplate(
            Environment env, 
            CloudEventStreamMessageConverter messageConverter) {
        RabbitStreamTemplate template = new RabbitStreamTemplate(env, "stream.queue1");
        template.setProducerCustomizer((name, builder) -> builder.name("test"));
        template.setMessageConverter(messageConverter);
        return template;
    }
}
