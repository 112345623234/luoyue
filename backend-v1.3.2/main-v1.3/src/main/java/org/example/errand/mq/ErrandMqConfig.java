package org.example.errand.mq;

import org.example.errand.config.ErrandProperties;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@Configuration
public class ErrandMqConfig {

    @Resource
    private ErrandProperties errandProperties;

    @Bean
    public DirectExchange errandExchange() {
        return new DirectExchange(errandProperties.getMq().getExchange(), true, false);
    }

    @Bean
    public Queue errandTimeoutExecQueue() {
        return QueueBuilder.durable(errandProperties.getMq().getQueueTimeoutExec()).build();
    }

    @Bean
    public Queue errandTimeoutDelayQueue() {
        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", errandProperties.getMq().getExchange());
        args.put("x-dead-letter-routing-key", errandProperties.getMq().getRoutingTimeoutExec());
        return QueueBuilder.durable(errandProperties.getMq().getQueueTimeoutDelay()).withArguments(args).build();
    }

    @Bean
    public Binding bindDelayQueue() {
        return BindingBuilder.bind(errandTimeoutDelayQueue())
                .to(errandExchange())
                .with(errandProperties.getMq().getRoutingTimeoutDelay());
    }

    @Bean
    public Binding bindExecQueue() {
        return BindingBuilder.bind(errandTimeoutExecQueue())
                .to(errandExchange())
                .with(errandProperties.getMq().getRoutingTimeoutExec());
    }
}
