package org.example.errand.mq;

import org.example.errand.config.ErrandProperties;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class ErrandTimeoutProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private ErrandProperties errandProperties;

    public void sendTimeoutEvent(TaskTimeoutPayload payload, Integer delayMinutes) {
        long delayMs = delayMinutes.longValue() * 60L * 1000L;
        rabbitTemplate.convertAndSend(
                errandProperties.getMq().getExchange(),
                errandProperties.getMq().getRoutingTimeoutDelay(),
                payload,
                message -> {
                    message.getMessageProperties().setExpiration(String.valueOf(delayMs));
                    message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                    return message;
                }
        );
    }
}
