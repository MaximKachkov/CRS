package com.mycompany.crsproject.service;

import com.mycompany.crsproject.model.EmailNotificationLog;
import com.mycompany.crsproject.repository.EmailNotificationLogRepository;
import com.mycompany.crsproject.util.EmailUtil;
import com.mycompany.crsproject.util.EmailValidatorUtil;
import com.mycompany.crsproject.util.IdGeneratorUtil;

import java.time.LocalDateTime;

public class EmailNotificationService {

    private final EmailNotificationLogRepository logRepository;

    public EmailNotificationService() {
        // default wiring for normal app usage
        this.logRepository = new EmailNotificationLogRepository();
    }

    public void sendTestEmail(String toEmail) {
        // quick helper for verifying SMTP/email config
        sendAndLog(
                toEmail,
                "CRS Email Test",
                "This is a test email from the Course Recovery System.\n\nIf you received this, email configuration is working."
        );
    }

    public void sendAndLog(String to, String subject, String body) {
        // basic email format validation to avoid sending to invalid recipients
        if (!EmailValidatorUtil.isValid(to)) {
            throw new ServiceException("Invalid recipient email format: " + to);
        }

        // create a unique id for this sending attempt
        String id = IdGeneratorUtil.newId("EML");
        LocalDateTime now = LocalDateTime.now();

        boolean success = false;
        String error = null;

        try {
            // actual email sending (may throw if SMTP fails)
            EmailUtil.sendEmail(to.trim(), subject, body);
            success = true;
        } catch (Exception e) {
            // capture error text for log + rethrow as service exception
            error = e.getMessage();
            throw new ServiceException("Email sending failed: " + error, e);
        } finally {
            // always log the attempt (even if sending failed)
            EmailNotificationLog log = new EmailNotificationLog(id, to.trim(), subject, now, success, error);
            logRepository.add(log);
        }
    }
}
