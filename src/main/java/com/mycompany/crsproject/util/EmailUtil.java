package com.mycompany.crsproject.util;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.io.InputStream;
import java.util.Properties;

public class EmailUtil {

    private static Properties cachedProps;

    private EmailUtil() {}

    public static void sendEmail(String to, String subject, String body) {
        if (to == null || to.isBlank()) {
            throw new IllegalArgumentException("Recipient email is required"); // basic required field check
        }

        String s = subject == null ? "" : subject; // null-safe subject
        String b = body == null ? "" : body; // null-safe body

        Properties props = loadProps(); // load SMTP settings once and reuse
        String from = require(props.getProperty("mail.from"), "mail.from");
        String username = require(props.getProperty("mail.username"), "mail.username");
        String password = require(props.getProperty("mail.password"), "mail.password");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password); // provide SMTP login credentials
            }
        });

        try {
            MimeMessage msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(from));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
            msg.setSubject(s);
            msg.setText(b);
            Transport.send(msg); // actual send happens here
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e); // keep original exception as cause
        }
    }

    private static Properties loadProps() {
        if (cachedProps != null) return cachedProps; // cache props so we don't re-read file repeatedly

        try (InputStream in = EmailUtil.class.getClassLoader().getResourceAsStream("email.properties")) {
            if (in == null) throw new RuntimeException("email.properties not found in src/main/resources");

            Properties p = new Properties();
            p.load(in);
            applyEnvOverrides(p);

            // sanity check that essential SMTP fields exist
            require(p.getProperty("mail.smtp.host"), "mail.smtp.host");
            require(p.getProperty("mail.smtp.port"), "mail.smtp.port");
            require(p.getProperty("mail.smtp.auth"), "mail.smtp.auth");
            require(p.getProperty("mail.smtp.starttls.enable"), "mail.smtp.starttls.enable");

            cachedProps = p;
            return p;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load email.properties: " + e.getMessage(), e);
        }
    }

    private static void applyEnvOverrides(Properties p) {
        setFromEnv(p, "mail.smtp.host", "CRS_MAIL_SMTP_HOST");
        setFromEnv(p, "mail.smtp.port", "CRS_MAIL_SMTP_PORT");
        setFromEnv(p, "mail.smtp.auth", "CRS_MAIL_SMTP_AUTH");
        setFromEnv(p, "mail.smtp.starttls.enable", "CRS_MAIL_SMTP_STARTTLS_ENABLE");
        setFromEnv(p, "mail.from", "CRS_MAIL_FROM");
        setFromEnv(p, "mail.username", "CRS_MAIL_USERNAME");
        setFromEnv(p, "mail.password", "CRS_MAIL_PASSWORD");
    }

    private static void setFromEnv(Properties p, String key, String envName) {
        String value = System.getenv(envName);
        if (value != null && !value.isBlank()) {
            p.setProperty(key, value.trim());
        }
    }

    private static String require(String value, String key) {
        if (value == null || value.isBlank()) {
            throw new RuntimeException("Missing required email property: " + key); // fail fast on misconfig
        }
        return value.trim();
    }
}
