package com.example.TatFinance.service;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MailServiceImpl implements MailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private  String from;

    @Override
    public void sendBudgetWarning(String email, String budgetName, int percent) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(from);
        message.setTo(email);
        message.setSubject("⚠️ Budget warning");

        message.setText(
                "Hello!\n\n" +
                        "You have reached " + percent + "% of your budget \"" + budgetName + "\".\n\n" +
                        "We recommend reviewing your expenses.\n\n" +
                        "Finance Tracker"
        );

        mailSender.send(message);

        log.info("Budget warning sent to " + email);
    }

    @Override
    public void sendWelcomeEmail(String email) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("🎉 Welcome to Finance Tracker");

        message.setText(
                "Hello!\n\n" +
                        "Your account has been successfully created.\n\n" +
                        "Start tracking your finances today!\n\n" +
                        "Finance Tracker"
        );

        mailSender.send(message);

    }
}
