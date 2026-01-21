package com.mcampo.cloudevents.stream;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import com.mcampo.cloudevents.stream.Receiver;

@Configuration
public class AppConfiguration {

    @Bean
    public Receiver receiver1() {
        return new Receiver("receiver-1");
    }

    @Bean
    public Receiver receiver2() {
        return new Receiver("receiver-2");
    }
    
}
