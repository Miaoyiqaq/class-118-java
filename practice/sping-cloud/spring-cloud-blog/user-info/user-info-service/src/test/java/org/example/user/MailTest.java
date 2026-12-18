package org.example.user;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

@SpringBootTest
public class MailTest {
    @Autowired
    private JavaMailSender mailSender;


    @Test
    void send() throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false);
        helper.setFrom("2584963786@qq.com", "缪懿大王亲启");
        helper.setTo("Miaoyiqaq@outlook.com");
        helper.setSubject("测试邮件发送");
        helper.setText("<h1>用户注册成功<h1>", true);
        mailSender.send(message);
    }
}
