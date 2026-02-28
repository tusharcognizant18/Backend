package com.cts.riskguard.auth.mail;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

	private static final Logger log = LoggerFactory.getLogger(EmailService.class);

	private final JavaMailSender mailSender;

	@Value("${spring.mail.username:}")
	private String from;

	@Value("${riskguard.otp.log-on-mail-failure:false}")
	private boolean logOtpOnMailFailure;

	public EmailService(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	@Async
	public void sendOtp(String to, String otp) {
		String recipient = to == null ? null : to.trim();
		if (recipient == null || recipient.isBlank()) {
			log.warn("OTP email not sent because recipient email is blank");
			return;
		}
		if (from == null || from.isBlank()) {
			// If spring.mail.username isn't configured, JavaMail can't construct a valid From address.
			log.warn("OTP email not sent because spring.mail.username is not configured.");
			if (logOtpOnMailFailure) {
				log.warn("DEV OTP (email not configured) for {} => {}", recipient, otp);
			}
			return;
		}

		try {
			SimpleMailMessage message = new SimpleMailMessage();
			message.setFrom(from);
			message.setTo(recipient);
			message.setSubject("RiskGuard OTP Verification");
			message.setText("Your OTP is: " + otp + "\nThis OTP is valid for 10 minutes.");
			mailSender.send(message);
			log.info("OTP email sent to {} (from={})", recipient, from);
		} catch (Exception ex) {
			// Don't break the auth flow due to mail issues; but make the root cause visible.
			log.error("Failed to send OTP email to {} (from={}). Check SMTP configuration.", recipient, from, ex);
			if (logOtpOnMailFailure) {
				log.warn("DEV OTP (mail send failed) for {} => {}", recipient, otp);
			}
		}
	}
}
