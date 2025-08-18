package com.join.tab;

import java.util.Properties;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class MailTest {
    public static void main(String[] args) throws Exception {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication("dimacheban23@gmail.com", "pktxxfbvqbrvscai");
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress("dimacheban23@gmail.com"));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse("dimacheban23@gmail.com"));
        message.setSubject("Test");
        message.setText("Hello!");

        Transport.send(message);
        System.out.println("Sent!");
    }
}
