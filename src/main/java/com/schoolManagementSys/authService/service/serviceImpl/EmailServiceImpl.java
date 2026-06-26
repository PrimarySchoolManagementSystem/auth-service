package com.schoolManagementSys.authService.service.serviceImpl;

import com.schoolManagementSys.authService.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {
//    @Autowired
//    private JavaMailSender mailSender;
//
//    @Override
//    public void sendPasswordResetEmail(String toEmail, String token) {
//
//        String resetLink =
//                "https://frontend/reset-password?token=" + token;
//
//        SimpleMailMessage message = new SimpleMailMessage();
//        message.setTo(toEmail);
//        message.setSubject("Password Reset");
//        message.setText(
//                "Click the link below to reset your password:\n\n" + resetLink
//        );
//
//        mailSender.send(message);
//    }



    @Override
    public void sendPasswordResetEmail(String toEmail, String token) {
        String resetLink =
                "https://your-frontend/reset-password?token=" + token;

        // For now, just log (replace with JavaMailSender later)
        System.out.println("Sending password reset email to " + toEmail);
        System.out.println("Reset link: " + resetLink);

        // Later:
        // mailSender.send(...)
    }
}
