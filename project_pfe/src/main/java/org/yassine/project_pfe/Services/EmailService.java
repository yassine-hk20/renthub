package org.yassine.project_pfe.Services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendSimpleEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    public void sendHtmlEmail(String to, String subject, String htmlBody) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlBody, true);
        mailSender.send(message);
    }

    public void sendVerificationEmail(String to, String token) throws MessagingException {
        String subject = "Email Verification - RentalHub";
        String verificationUrl = "http://localhost:8081/api/auth/verify?token=" + token;
        String htmlBody = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Email Verification</title>
            </head>
            <body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f5f5f5;">
                <table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0">
                    <tr>
                        <td align="center" style="padding: 40px 20px;">
                            <table role="presentation" width="600" cellspacing="0" cellpadding="0" border="0" style="background-color: #ffffff; border-radius: 12px; box-shadow: 0 4px 20px rgba(0,0,0,0.1);">
                                <tr>
                                    <td style="padding: 40px;">
                                        <div style="text-align: center; margin-bottom: 30px;">
                                            <div style="width: 60px; height: 60px; background: linear-gradient(135deg, #6b46c1, #8b5cf6); border-radius: 50%; display: inline-flex; align-items: center; justify-content: center; margin-bottom: 20px;">
                                                <span style="color: white; font-size: 28px; font-weight: bold;">R</span>
                                            </div>
                                            <h1 style="color: #1f2937; font-size: 28px; margin: 0; font-weight: 600;">Welcome to RentalHub!</h1>
                                        </div>
                                        <p style="color: #4b5563; font-size: 16px; line-height: 1.6; text-align: center;">Thank you for joining us! Please verify your email address to get started.</p>
                                        <div style="text-align: center; margin: 35px 0;">
                                            <a href="%s" style="display: inline-block; background: linear-gradient(135deg, #6b46c1, #8b5cf6); color: white; padding: 16px 40px; text-decoration: none; border-radius: 8px; font-weight: 600; font-size: 16px; box-shadow: 0 4px 15px rgba(107, 70, 193, 0.3);">
                                                Verify Email Address
                                            </a>
                                        </div>
                                        <p style="color: #6b7280; font-size: 14px; text-align: center;">Or copy and paste this link:</p>
                                        <p style="background-color: #f3f4f6; padding: 12px; border-radius: 6px; word-break: break-all; font-family: monospace; font-size: 13px; color: #4b5563; text-align: center; margin: 10px 0;">%s</p>
                                        <div style="border-top: 1px solid #e5e7eb; margin-top: 30px; padding-top: 20px;">
                                            <p style="color: #9ca3af; font-size: 12px; text-align: center; margin: 0;">This link will expire in 24 hours. If you didn't create an account, you can safely ignore this email.</p>
                                        </div>
                                    </td>
                                </tr>
                            </table>
                            <p style="color: #9ca3af; font-size: 12px; text-align: center; margin-top: 20px;">2025 RentalHub. All rights reserved.</p>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """.formatted(verificationUrl, verificationUrl);

        sendHtmlEmail(to, subject, htmlBody);
    }

    public void sendPasswordResetCodeEmail(String to, String code) throws MessagingException {
        String subject = "Password Reset Code - RentalHub";
        String htmlBody = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Password Reset Code</title>
            </head>
            <body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f5f5f5;">
                <table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0">
                    <tr>
                        <td align="center" style="padding: 40px 20px;">
                            <table role="presentation" width="600" cellspacing="0" cellpadding="0" border="0" style="background-color: #ffffff; border-radius: 12px; box-shadow: 0 4px 20px rgba(0,0,0,0.1);">
                                <tr>
                                    <td style="padding: 40px;">
                                        <div style="text-align: center; margin-bottom: 30px;">
                                            <div style="width: 60px; height: 60px; background: linear-gradient(135deg, #6b46c1, #8b5cf6); border-radius: 50%; display: inline-flex; align-items: center; justify-content: center; margin-bottom: 20px;">
                                                <span style="color: white; font-size: 24px;">&#128274;</span>
                                            </div>
                                            <h1 style="color: #1f2937; font-size: 28px; margin: 0; font-weight: 600;">Password Reset</h1>
                                        </div>
                                        <p style="color: #4b5563; font-size: 16px; line-height: 1.6; text-align: center;">You requested a password reset. Use the verification code below:</p>
                                        <div style="text-align: center; margin: 35px 0; background: linear-gradient(135deg, #f3f4f6, #e5e7eb); padding: 30px; border-radius: 12px; border: 2px dashed #6b46c1;">
                                            <p style="color: #6b7280; font-size: 14px; margin: 0 0 10px 0; text-transform: uppercase; letter-spacing: 2px; font-weight: 600;">Verification Code</p>
                                            <div style="font-size: 48px; font-weight: 700; color: #6b46c1; letter-spacing: 8px; font-family: 'Courier New', monospace;">%s</div>
                                        </div>
                                        <p style="color: #4b5563; font-size: 14px; line-height: 1.6; text-align: center;">Enter this code on the password reset page to continue.</p>
                                        <div style="border-top: 1px solid #e5e7eb; margin-top: 30px; padding-top: 20px;">
                                            <p style="color: #9ca3af; font-size: 12px; text-align: center; margin: 0;">This code will expire in 15 minutes. If you didn't request a password reset, you can safely ignore this email.</p>
                                        </div>
                                    </td>
                                </tr>
                            </table>
                            <p style="color: #9ca3af; font-size: 12px; text-align: center; margin-top: 20px;">2025 RentalHub. All rights reserved.</p>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """.formatted(code);

        sendHtmlEmail(to, subject, htmlBody);
    }

    public void sendNotificationEmail(String to, String title, String message) throws MessagingException {
        String subject = "RentalHub Notification";
        String htmlBody = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>RentalHub Notification</title>
            </head>
            <body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #f5f5f5;">
                <table role="presentation" width="100%" cellspacing="0" cellpadding="0" border="0">
                    <tr>
                        <td align="center" style="padding: 40px 20px;">
                            <table role="presentation" width="600" cellspacing="0" cellpadding="0" border="0" style="background-color: #ffffff; border-radius: 12px; box-shadow: 0 4px 20px rgba(0,0,0,0.1);">
                                <tr>
                                    <td style="padding: 40px;">
                                        <div style="text-align: center; margin-bottom: 30px;">
                                            <div style="width: 60px; height: 60px; background: linear-gradient(135deg, #6b46c1, #8b5cf6); border-radius: 50%; display: inline-flex; align-items: center; justify-content: center; margin-bottom: 20px;">
                                                <span style="color: white; font-size: 28px; font-weight: bold;">R</span>
                                            </div>
                                            <h1 style="color: #1f2937; font-size: 24px; margin: 0; font-weight: 600;">%s</h1>
                                        </div>
                                        <div style="background-color: #f9fafb; padding: 20px; border-radius: 8px; margin: 20px 0;">
                                            <p style="color: #4b5563; font-size: 16px; line-height: 1.6; margin: 0;">%s</p>
                                        </div>
                                        <div style="border-top: 1px solid #e5e7eb; margin-top: 30px; padding-top: 20px;">
                                            <p style="color: #9ca3af; font-size: 12px; text-align: center; margin: 0;">This is an automated message from RentalHub. Please do not reply to this email.</p>
                                        </div>
                                    </td>
                                </tr>
                            </table>
                            <p style="color: #9ca3af; font-size: 12px; text-align: center; margin-top: 20px;">2025 RentalHub. All rights reserved.</p>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """.formatted(title, message);

        sendHtmlEmail(to, subject, htmlBody);
    }
}
