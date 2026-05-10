package com.example.TatFinance.service;

public interface MailService {

    void sendBudgetWarning(String email, String budgetName, int percent);


    void sendWelcomeEmail(String email);
}
