package org.example.errand.config;

import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.DefaultClassMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ configuration for message serialization
 */
@Configuration
public class RabbitMQConfig {

    /**
     * Configure message converter to handle class deserialization
     * Uses Jackson2JsonMessageConverter which is safer than Java serialization
     */
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter();
        
        // Configure class mapper to trust specific packages
        DefaultClassMapper classMapper = new DefaultClassMapper();
        classMapper.setTrustedPackages(
            "java.lang",
            "java.util",
            "org.example.errand.mq",
            "org.example.errand.entity",
            "org.example.errand.dto"
        );
        
        converter.setClassMapper(classMapper);
        return converter;
    }

    /**
     * Configure simple rabbit listener container factory with JSON message converter
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            Jackson2JsonMessageConverter messageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        factory.setPrefetchCount(1);
        factory.setConcurrentConsumers(3);
        factory.setMaxConcurrentConsumers(10);
        factory.setDefaultRequeueRejected(false);
        return factory;
    }
}
