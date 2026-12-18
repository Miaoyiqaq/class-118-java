package org.example.user.listener;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import lombok.extern.slf4j.Slf4j;
import org.example.common.exception.BlogException;
import org.example.common.utils.JSONUtil;
import org.example.common.utils.Mail;
import org.example.user.constant.Constants;
import org.example.user.dataobject.UserInfo;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class UserQueueListener {
    @Autowired
    private Mail mail;
//    @RabbitListener(queues = Constants.USER_QUEUE_NAME)
//    public void handler(Message message, Channel channel) throws IOException {
//        long deliveryTag = message.getMessageProperties().getDeliveryTag();
//        try {
//            String body = new String(message.getBody());
//            log.info("收到用户信息:{}", body);
//            //todo 发送注册成功邮件
//            //确认应答
//            channel.basicAck(deliveryTag, true);
//
//        } catch (Exception e) {
//            //否定确认
//            channel.basicNack(deliveryTag, true, true);
//            log.warn("邮件发送失败,e:", e);
//        }
    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = Constants.USER_QUEUE_NAME, durable = "true"),
            exchange = @Exchange(value = Constants.USER_EXCHANGE_NAME, type = ExchangeTypes.FANOUT)
    ))
    public void handler(Message message, Channel channel) throws IOException {
        long deliveryTag = message.getMessageProperties().getDeliveryTag();
        try {
            String body = new String(message.getBody());
            log.info("收到用户信息:{}", body);
            //发送注册成功邮件
            UserInfo userinfo = JSONUtil.parseJson(body, UserInfo.class);
            mail.send(userinfo.getEmail(), "你的账号注册成功", buildContent(userinfo.getUserName()));
            //确认应答
            channel.basicAck(deliveryTag, true);
            log.info("邮件发送成功:" + userinfo.getUserName());

        } catch (Exception e) {
            //否定确认
            channel.basicNack(deliveryTag, true, true);
            log.warn("邮件发送失败,e:", e);
        }

    }
    private String buildContent(String userName) {
        StringBuilder builder = new StringBuilder();
        builder.append(userName).append(",你好!").append("<br/>");
        builder.append("你成功注册了博客系统的账号,很高兴你的加入,再见!").append("<br/>");
        builder.append("你的注册信息如下:").append("<br/>");
        builder.append("用户名:").append(userName).append("<br/>");
        builder.append("为了你的账号安全,请妥善保管你的登录信息.遇到任何问题,欢迎联系我们:2584963786@qq.com");
        return builder.toString();
    }
}
