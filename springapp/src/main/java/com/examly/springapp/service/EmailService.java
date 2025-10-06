package com.examly.springapp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.stereotype.Service;

 /**
 * Service responsible for sending email
 */
@Service
public class EmailService {
    @Autowired
    private JavaMailSender mailSender;
    
    /**
     * sends email to the user.
     *
     * @param to            Email associated to user
     * @param subject       Subject of the email
     * @param from          Email associated to App
     */
    public void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        mailSender.send(message);
    }
}
