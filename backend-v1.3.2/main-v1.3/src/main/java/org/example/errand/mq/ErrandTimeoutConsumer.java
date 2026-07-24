package org.example.errand.mq;

import com.rabbitmq.client.Channel;
import org.example.errand.service.ErrandTaskService;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class ErrandTimeoutConsumer {

    @Resource
    private ErrandTaskService errandTaskService;

    @RabbitListener(queues = "#{@errandProperties.mq.queueTimeoutExec}")
    public void consume(TaskTimeoutPayload payload, Message message, Channel channel) throws Exception {
        long tag = message.getMessageProperties().getDeliveryTag();
        try {
            errandTaskService.handleTaskTimeout(payload.getTaskId(), payload.getGrabRecordId());
            channel.basicAck(tag, false);
        } catch (Exception ex) {
            channel.basicNack(tag, false, false);
            throw ex;
        }
    }
}
